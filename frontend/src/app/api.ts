import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, finalize } from 'rxjs';

export interface Question { titre: string; texte: string; action: string; ok: () => void; }

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  readonly erreur = signal('');
  readonly info = signal('');
  readonly question = signal<Question | null>(null);
  /** Vrai pendant un envoi : évite les doubles soumissions. */
  readonly occupe = signal(false);

  get<T = any[]>(url: string, ok: (r: T) => void) { this.run(this.http.get<T>('/api' + url), ok); }
  post(url: string, corps: object, ok: () => void) { this.envoyer(this.http.post('/api' + url, corps), ok); }
  put(url: string, ok: () => void, corps: object = {}) { this.envoyer(this.http.put('/api' + url, corps), ok); }
  patch(url: string, ok: () => void) { this.envoyer(this.http.patch('/api' + url, {}), ok); }
  delete(url: string, ok: () => void) { this.envoyer(this.http.delete('/api' + url), ok); }

  private minuteur?: ReturnType<typeof setTimeout>;
  annoncer(texte: string) {
    clearTimeout(this.minuteur);
    this.info.set(texte);
    this.minuteur = setTimeout(() => this.info.set(''), 4000);
  }

  private envoyer(appel: Observable<unknown>, ok: () => void) {
    this.erreur.set('');
    this.occupe.set(true);
    this.run(appel.pipe(finalize(() => this.occupe.set(false))), ok);
  }
  private run<T>(appel: Observable<T>, ok: (r: T) => void) {
    appel.subscribe({
      next: ok,
      error: (e: HttpErrorResponse) => {
        if (e.status === 404 && e.url?.endsWith('/stage')) return; // étudiant sans stage : cas normal
        const champs = Object.entries(e.error?.champs ?? {}).map(([k, v]) => `${k} : ${v}`).join(', ');
        this.erreur.set((e.error?.message ?? (e.status >= 400 && e.status < 500 ? 'Saisie refusée, vérifiez les champs.' : 'Serveur injoignable')) + (champs ? ` (${champs})` : ''));
      }
    });
  }
}
