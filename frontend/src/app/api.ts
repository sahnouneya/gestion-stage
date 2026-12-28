import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  readonly erreur = signal('');

  get<T = any[]>(url: string, ok: (r: T) => void) { this.run(this.http.get<T>('/api' + url), ok); }
  post(url: string, corps: object, ok: () => void) { this.run(this.http.post('/api' + url, corps), ok); }
  put(url: string, ok: () => void, corps: object = {}) { this.run(this.http.put('/api' + url, corps), ok); }
  patch(url: string, ok: () => void) { this.run(this.http.patch('/api' + url, {}), ok); }
  delete(url: string, ok: () => void) { this.run(this.http.delete('/api' + url), ok); }

  private run<T>(appel: Observable<T>, ok: (r: T) => void) {
    this.erreur.set('');
    appel.subscribe({
      next: ok,
      error: (e: HttpErrorResponse) => {
        if (e.status === 404 && e.url?.endsWith('/stage')) return; // étudiant sans stage : cas normal
        const champs = Object.entries(e.error?.champs ?? {}).map(([k, v]) => `${k} : ${v}`).join(', ');
        this.erreur.set(`${e.status} - ${e.error?.message ?? 'Serveur injoignable'} ${champs}`);
      }
    });
  }
}
