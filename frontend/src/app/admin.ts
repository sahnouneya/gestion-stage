import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { DemandesAdmin } from './demande';
import { Champ, Crud } from './crud';
import { TableauBord } from './tableau-bord';

const champs = (liste: string): Champ[] => liste.split(',').map(x => {
  const [cle, libelle, exemple] = x.split(':');
  return { cle, libelle, exemple };
});
const PERSONNE = 'nom:Nom:Ex. Ben Ali,prenom:Prénom:Ex. Amine,email:Email:prenom.nom@iit.tn,telephone:Téléphone:+216 … … …,';

@Component({
  imports: [Crud, FormsModule, DemandesAdmin, TableauBord],
  template: `
    <div class="onglets">
      @for (o of onglets; track o) { <button [class.actif]="o === onglet" (click)="choisir(o)">{{ o }}
        @if (o === 'Affectations' && stats.etudiantsSansEncadrant) { <span class="compteur">{{ stats.etudiantsSansEncadrant }}</span> }</button> }
    </div>
    @switch (onglet) {
      @case ('Étudiants') { <app-crud titre="Étudiants" url="/etudiants" role="ETUDIANT" [champs]="etudiant" /> }
      @case ('Enseignants') { <app-crud titre="Enseignants" url="/enseignants" role="ENSEIGNANT" [champs]="enseignant" /> }
      @case ('Filières') { <app-crud titre="Filières" url="/filieres" [champs]="filiere" /> }
      @case ('Entreprises') { <app-crud titre="Entreprises d’accueil" url="/entreprises" [champs]="entreprise" /> }
      @case ('Affectations') {
        <section class="carte liste">
          <div class="titre"><div><h2>Affecter un enseignant à un étudiant</h2><span>{{ bilan }}</span></div></div>
          <table>
            <thead><tr><th>Étudiant</th><th>Matricule</th><th>Encadrant actuel</th><th>Nouvel encadrant</th><th class="fin">Action</th></tr></thead>
            <tbody>
            @for (e of etudiants; track e.id) {
              <tr [class.a-traiter]="!e.encadrantId"><td><b>{{ e.prenom }} {{ e.nom }}</b></td><td class="code">{{ e.matricule }}</td>
                <td>@if (e.encadrantId) { {{ e.encadrantNom }} } @else { <span class="badge">Aucun</span> }</td>
                <td><select [ngModel]="choix[e.id] ?? ''" (ngModelChange)="choix[e.id] = $event" [attr.aria-label]="'Nouvel encadrant de ' + e.prenom + ' ' + e.nom">
                  <option value="">Choisir…</option>
                  @for (p of enseignants; track p.id) { <option [value]="p.id">{{ p.prenom }} {{ p.nom }}</option> }
                </select></td>
                <td class="fin"><button [class.secondaire]="e.encadrantId" [disabled]="!choix[e.id]" (click)="affecter(e.id)">{{ e.encadrantId ? 'Enregistrer' : 'Affecter' }}</button></td></tr>
            }
            </tbody>
          </table>
        </section>
      }
      @case ('Nouveau stage') {
        <section class="carte"><h2>Affecter un stage à un étudiant</h2>
          <div class="grille">
            <label>Étudiant sans stage <select [(ngModel)]="nouveau.etudiantId">
              @for (e of etudiants; track e.id) { <option [ngValue]="e.id">{{ e.prenom }} {{ e.nom }}</option> }
            </select></label>
            <label>Entreprise <select [(ngModel)]="nouveau.entrepriseId">
              @for (e of entreprises; track e.id) { <option [ngValue]="e.id">{{ e.raisonSociale }}</option> }
            </select></label>
            <label>Sujet <input [(ngModel)]="nouveau.sujet"></label>
            <label>Date de début <input type="date" [(ngModel)]="nouveau.dateDebut"></label>
            <label>Date de fin <input type="date" [(ngModel)]="nouveau.dateFin"></label>
            <label>Tuteur en entreprise <input [(ngModel)]="nouveau.tuteurEntreprise"></label>
          </div>
          <button (click)="affecterStage()">Affecter le stage</button>
          <p class="succes">{{ message }}</p>
        </section>
      }
      @case ('Demandes') { <app-demandes-admin (traitee)="chargerStats()" /> }
      @default {
        <app-tableau-bord [stats]="stats" (aller)="choisir($event)" />
      }
    }`
})
export class Admin {
  private api = inject(Api);
  onglets = ['Tableau de bord', 'Étudiants', 'Enseignants', 'Filières', 'Entreprises', 'Affectations', 'Nouveau stage', 'Demandes'];
  onglet = this.onglets[0];
  stats: any = {}; etudiants: any[] = []; enseignants: any[] = [];
  etudiant = champs(PERSONNE + 'matricule:Matricule:ET2026005,filiere:Filière,niveau:Niveau:3ème année');
  enseignant = champs(PERSONNE + 'grade:Grade,departement:Département,specialite:Spécialité');
  entreprise = champs('raisonSociale:Raison sociale,secteurActivite:Secteur,adresse:Adresse,ville:Ville,email:Email,telephone:Téléphone,siteWeb:Site web');

  filiere = champs('nom:Nom de la filière');
  ngOnInit() { this.choisir(this.onglet); }
  entreprises: any[] = []; nouveau: any = {}; message = '';
  chargerStage() {
    this.api.get('/etudiants/sans-stage', r => this.etudiants = r);
    this.api.get('/entreprises', r => this.entreprises = r);
  }
  affecterStage() {
    this.message = '';
    this.api.post('/stages', this.nouveau, () => {
      this.nouveau = {};
      this.message = 'Stage affecté à l’étudiant.';
      this.chargerStage();
    });
  }
  choisir(o: string) {
    this.message = '';
    if (o === 'Nouveau stage') this.chargerStage();
    this.onglet = o;
    this.api.erreur.set('');
    this.chargerStats();
    if (o === 'Affectations') { this.choix = {}; this.charger(); }
    if (o === 'Étudiants') {
      this.api.get('/filieres', r => this.etudiant = this.etudiant.map(c =>
        c.cle === 'filiere' ? { ...c, options: r.map(f => f.nom) } : c));
    }
  }
  chargerStats() { this.api.get<any>('/statistiques', r => this.stats = r); }
  charger() {
    this.api.get('/etudiants', r => this.etudiants = r);
    this.api.get('/enseignants', r => this.enseignants = r);
  }
  choix: Record<number, string> = {};
  get bilan() {
    const total = this.etudiants.length, reste = this.etudiants.filter(e => !e.encadrantId).length, faits = total - reste;
    const s = (n: number) => n > 1 ? 's' : '';
    return `${faits} étudiant${s(faits)} affecté${s(faits)} sur ${total}` + (reste ? ` — ${reste} étudiant${s(reste)} en attente d’encadrant.` : '.');
  }
  affecter(id: number) {
    this.api.put(`/etudiants/${id}/encadrant/${this.choix[id]}`, () => { delete this.choix[id]; this.charger(); this.chargerStats(); });
  }
}
