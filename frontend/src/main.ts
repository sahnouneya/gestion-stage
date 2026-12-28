import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, RouterOutlet, Routes } from '@angular/router';
import { Admin } from './app/admin';
import { Api } from './app/api';
import { Auth, Connexion, jetonInterceptor, roleRequis } from './app/auth';
import { Enseignant } from './app/enseignant';
import { Etudiant } from './app/etudiant';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: `
    <header class="navbar">
      @if (auth.session()) { <i class="sceau" aria-hidden="true"><svg class="ico"><use href="icones.svg#etudiant" /></svg></i> }
      @else { <img src="logo-iit.png" alt="IIT, Institut International de Technologie"> }
      <h1><small>IIT · Université Nord Américaine Privée</small>Gestion des stages</h1>
      @if (auth.session(); as s) {
        <div class="compte"><i class="avatar" aria-hidden="true">{{ initiales(s.nom) }}</i><span><b>{{ s.nom }}</b><br>{{ roles[s.role] }}</span>
          <button class="secondaire" (click)="auth.fermer()"><svg class="ico"><use href="icones.svg#sortie" /></svg> Se déconnecter</button></div>
      }
    </header>
    <main>
      <p class="erreur" role="alert">{{ api.erreur() }}</p>
      <router-outlet />
    </main>
    <footer>
      <b>IIT, Institut International de Technologie</b>
      <span>Université Nord Américaine Privée. Gestion des stages et du suivi des étudiants, 2026/2027.</span>
    </footer>`
})
class App {
  api = inject(Api); auth = inject(Auth);
  initiales(nom: string) { return nom.split(' ').filter(Boolean).slice(0, 2).map(m => m[0].toUpperCase()).join(''); }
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
