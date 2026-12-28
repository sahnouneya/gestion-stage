import { HttpClient, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Component, Injectable, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CanActivateFn, Router } from '@angular/router';
import { Observable, catchError, finalize, firstValueFrom, from, shareReplay, switchMap, throwError } from 'rxjs';

export interface Session { id: number; role: 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT'; nom: string; }

@Injectable({ providedIn: 'root' })
export class Auth {
  private router = inject(Router);
  private http = inject(HttpClient);
  readonly session = signal<Session | null>(JSON.parse(sessionStorage.getItem('session') ?? 'null'));

  ouvrir(s: Session) {
    sessionStorage.setItem('session', JSON.stringify(s));
    this.session.set(s);
    this.router.navigate(['/' + s.role.toLowerCase()]);
  }
  fermer() {
    this.http.post('/auth/logout', {}).subscribe({ next: () => this.oublier(), error: () => this.oublier() });
  }
  oublier() {
    sessionStorage.removeItem('session');
    this.session.set(null);
    this.router.navigate(['/connexion']);
  }

  private enCours?: Observable<unknown>;
  /** Un seul renouvellement à la fois, même entre onglets : sinon la réutilisation révoque tout. */
  renouveler() {
    return this.enCours ??= from(navigator.locks.request('refresh', () =>
      firstValueFrom(this.http.post('/auth/refresh', {})))).pipe(
      finalize(() => this.enCours = undefined), shareReplay(1));
  }
}

export const jetonInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(Auth);
  return next(req).pipe(catchError((e: HttpErrorResponse) => {
    if (e.status !== 401 || req.url === '/auth/login' || req.url === '/auth/refresh') return throwError(() => e);
    return auth.renouveler().pipe(
      catchError(erreur => { auth.oublier(); return throwError(() => erreur); }),
      switchMap(() => next(req)));
  }));
};

export const roleRequis = (role: Session['role']): CanActivateFn => () =>
  inject(Auth).session()?.role === role || inject(Router).parseUrl('/connexion');

@Component({
  imports: [FormsModule],
  template: `
    <div class="accueil">
    <section class="carte connexion">
      <h2>Connexion</h2>
      <label>Email <input type="email" autocomplete="username" [(ngModel)]="email"></label>
      <label>Mot de passe <input type="password" autocomplete="current-password" [(ngModel)]="motDePasse" (keyup.enter)="connecter()"></label>
      <button (click)="connecter()">Se connecter</button>
      <p class="erreur" role="alert">{{ erreur() }}</p>
    </section>

    </div>`
})
export class Connexion {
  private http = inject(HttpClient);
  private auth = inject(Auth);
  email = ''; motDePasse = '';
  erreur = signal('');

  connecter() {
    this.erreur.set('');
    this.http.post<Session>('/auth/login', { email: this.email, motDePasse: this.motDePasse }).subscribe({
      next: s => this.auth.ouvrir(s),
      error: (e: HttpErrorResponse) => this.erreur.set(e.error?.message ?? 'Serveur injoignable')
    });
  }
}
