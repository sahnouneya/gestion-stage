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
      <p class="intro">Accédez à votre espace étudiant, encadrant ou responsable de stages.</p>
      <form (ngSubmit)="connecter()">
        <label for="email">Email</label>
        <div class="champ"><svg class="ico" aria-hidden="true"><use href="icones.svg#courriel" /></svg>
          <input id="email" name="email" type="email" required autocomplete="username" placeholder="prenom.nom@iit.tn" [(ngModel)]="email"></div>
        <div class="ligne"><label for="motDePasse">Mot de passe</label>
          <button type="button" class="lien" (click)="aide.set(true)">Mot de passe oublié ?</button></div>
        <div class="champ"><svg class="ico" aria-hidden="true"><use href="icones.svg#cadenas" /></svg>
          <input id="motDePasse" name="motDePasse" [type]="visible() ? 'text' : 'password'" required autocomplete="current-password" placeholder="••••••••" [(ngModel)]="motDePasse">
          <button type="button" class="voir" aria-label="Afficher le mot de passe" [attr.aria-pressed]="visible()" (click)="visible.set(!visible())">
            <svg class="ico" aria-hidden="true"><use [attr.href]="visible() ? 'icones.svg#oeil-barre' : 'icones.svg#oeil'" /></svg></button></div>
        <p class="erreur" role="alert">{{ erreur() }}</p>
        <button type="submit" [disabled]="envoi()"><svg class="ico" aria-hidden="true"><use href="icones.svg#entree" /></svg> {{ envoi() ? 'Connexion…' : 'Se connecter' }}</button>
      </form>
      <div class="ligne assistance"><span>Problème d’accès ?</span>
        <button type="button" class="lien" (click)="aide.set(true)">Contacter la scolarité</button></div>
      <p class="aide" role="status">{{ aide() ? 'Adressez-vous au service de la scolarité : un administrateur définira un nouveau mot de passe pour votre compte.' : '' }}</p>
    </section>
    <section class="vitrine">
      <img src="batiment.svg" alt="">
      <span class="etiquette"><svg class="ico" aria-hidden="true"><use href="icones.svg#valide" /></svg> Portail PFE &amp; Stages</span>
      <h2>Suivi des stages et du parcours étudiant</h2>
      <p>Centralisez vos conventions, échanges avec votre encadrant académique et évaluations de fin de stage.</p>
      <dl>
        <div><dt>Conventions</dt><dd>Dépôt et validation administrative</dd></div>
        <div><dt>Encadrement</dt><dd>Suivi régulier avec votre tuteur IIT</dd></div>
        <div><dt>Soutenances</dt><dd>Planification et notes finales</dd></div>
      </dl>
    </section>
    </div>`
})
export class Connexion {
  private http = inject(HttpClient);
  private auth = inject(Auth);
  email = ''; motDePasse = '';
  erreur = signal(''); visible = signal(false); aide = signal(false); envoi = signal(false);

  connecter() {
    if (this.envoi()) return;
    if (!this.email || !this.motDePasse) { this.erreur.set('Saisissez votre email et votre mot de passe.'); return; }
    this.erreur.set('');
    this.envoi.set(true);
    this.http.post<Session>('/auth/login', { email: this.email, motDePasse: this.motDePasse }).pipe(
      finalize(() => this.envoi.set(false))).subscribe({
      next: s => this.auth.ouvrir(s),
      error: (e: HttpErrorResponse) => this.erreur.set(e.error?.message ?? 'Serveur injoignable')
    });
  }
}
