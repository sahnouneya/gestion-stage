import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, RouterOutlet, Routes } from '@angular/router';
import { Admin } from './app/admin';
import { Api, Question } from './app/api';
import { Auth, Connexion, jetonInterceptor, roleRequis } from './app/auth';
import { Volet } from './app/commun';
import { Enseignant } from './app/enseignant';
import { Etudiant } from './app/etudiant';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Volet],
  template: `
    <header class="navbar">
      <i class="sceau" aria-hidden="true"><svg class="ico"><use href="icones.svg#etudiant" /></svg></i>
      <h1><small>IIT · Université Nord Américaine Privée</small>Gestion des stages</h1>
      @if (auth.session(); as s) {
        <div class="compte"><span><b>{{ s.nom }}</b><small>{{ roles[s.role] }}</small></span>
          <button class="secondaire" (click)="auth.fermer()">Se déconnecter</button></div>
      } @else { <span class="annee"><svg class="ico" aria-hidden="true"><use href="icones.svg#calendrier" /></svg> 2026 / 2027</span> }
    </header>
    <main>
      @if (api.erreur()) { <p class="bandeau" role="alert">{{ api.erreur() }}</p> }
      <router-outlet />
    </main>
    <footer>
      <b>IIT, Institut International de Technologie</b>
      <span>Université Nord Américaine Privée. Gestion des stages et du suivi des étudiants, 2026/2027.</span>
    </footer>
    <p class="annonce" role="status">{{ api.info() }}</p>
    @if (api.question(); as q) {
      <app-volet class="question" [titre]="q.titre" [precision]="q.texte" [action]="q.action" [danger]="true" (valider)="repondre(q)" (fermer)="api.question.set(null)" />
    }`
})
class App {
  api = inject(Api); auth = inject(Auth);
  repondre(q: Question) { this.api.question.set(null); q.ok(); }
  roles = { ADMIN: 'Administrateur pédagogique', ENSEIGNANT: 'Enseignant encadrant', ETUDIANT: 'Étudiant stagiaire' };
}

const routes: Routes = [
  { path: 'connexion', component: Connexion },
  { path: 'admin', component: Admin, canActivate: [roleRequis('ADMIN')] },
  { path: 'enseignant', component: Enseignant, canActivate: [roleRequis('ENSEIGNANT')] },
  { path: 'etudiant', component: Etudiant, canActivate: [roleRequis('ETUDIANT')] },
  { path: '**', redirectTo: 'connexion' }
];

bootstrapApplication(App, { providers: [provideRouter(routes), provideHttpClient(withInterceptors([jetonInterceptor]))] });
