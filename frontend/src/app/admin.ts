import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { DemandesAdmin } from './demande';
import { Champ, Crud } from './crud';
import { TableauBord } from './tableau-bord';

const champs = (liste: string): Champ[] => liste.split(',').map(x => {
  const [cle, libelle, exemple] = x.split(':');
  return { cle: cle.replace('*', ''), libelle, exemple, requis: cle.endsWith('*') };
});
const PERSONNE = 'nom*:Nom,prenom*:Prénom,email*:Email:prenom.nom@iit.tn,telephone:Téléphone,';

@Component({
  imports: [Crud, FormsModule, DemandesAdmin, TableauBord],
  template: `
    <nav class="onglets" aria-label="Espace administrateur">
      @for (o of onglets; track o) { <button [class.actif]="o === onglet" [attr.aria-current]="o === onglet ? 'page' : null" (click)="choisir(o)">{{ o }}
        @if (o === 'Affectations' && stats.etudiantsSansEncadrant) { <span class="compteur">{{ stats.etudiantsSansEncadrant }}</span> }</button> }
    </nav>
    @switch (onglet) {
      @case ('Étudiants') { <app-crud titre="Étudiants" ajout="Ajouter un étudiant" url="/etudiants" role="ETUDIANT" [champs]="etudiant" /> }
      @case ('Enseignants') { <app-crud titre="Enseignants" ajout="Ajouter un enseignant" url="/enseignants" role="ENSEIGNANT" [champs]="enseignant" /> }
      @case ('Filières') { <app-crud titre="Filières" ajout="Ajouter une filière" url="/filieres" [champs]="filiere" /> }
      @case ('Entreprises') { <app-crud titre="Entreprises d’accueil" ajout="Ajouter une entreprise" url="/entreprises" [champs]="entreprise" /> }
      @case ('Affectations') {
        <div class="entete"><div><h2>Affectation des encadrants</h2><p>{{ bilan }}</p></div></div>
        <section class="carte tableau">
          <table>
            <thead><tr><th>Étudiant</th><th>Matricule</th><th>Encadrant actuel</th><th>Nouvel encadrant</th><th class="fin"><span class="invisible">Action</span></th></tr></thead>
            <tbody>
            @for (e of etudiants; track e.id) {
              <tr><td><b>{{ e.prenom }} {{ e.nom }}</b></td><td>{{ e.matricule }}</td>
                <td>@if (e.encadrantId) { {{ e.encadrantNom }} } @else { <span class="statut EN_ATTENTE">À affecter</span> }</td>
                <td><select [ngModel]="choix[e.id] ?? ''" (ngModelChange)="choix[e.id] = $event" [attr.aria-label]="'Nouvel encadrant de ' + e.prenom + ' ' + e.nom">
                  <option value="">Choisir</option>
                  @for (p of enseignants; track p.id) { <option [value]="p.id" [disabled]="p.id === e.encadrantId">{{ p.prenom }} {{ p.nom }}</option> }
                </select></td>
                <td class="fin"><button class="secondaire" [disabled]="!choix[e.id] || api.occupe()" (click)="affecter(e.id)">Affecter</button></td></tr>
            } @empty { <tr><td colspan="5" class="vide">Aucun étudiant enregistré.</td></tr> }
            </tbody>
          </table>
        </section>
      }
      @case ('Nouveau stage') {
        <div class="entete"><div><h2>Nouveau stage</h2><p>{{ etudiants.length ? 'Ouvrir un stage pour un étudiant qui n’en a pas encore' : 'Tous les étudiants ont déjà un stage' }}</p></div></div>
        <form class="carte fiche" ngNativeValidate (ngSubmit)="affecterStage()">
          <label>Étudiant <select name="etudiant" required [(ngModel)]="nouveau.etudiantId">
            <option value="">Choisir</option>
            @for (e of etudiants; track e.id) { <option [ngValue]="e.id">{{ e.prenom }} {{ e.nom }}</option> }
          </select></label>
          <label>Entreprise <select name="entreprise" required [(ngModel)]="nouveau.entrepriseId">
            <option value="">Choisir</option>
            @for (e of entreprises; track e.id) { <option [ngValue]="e.id">{{ e.raisonSociale }}</option> }
          </select></label>
          <label class="large">Sujet <input name="sujet" required maxlength="200" [(ngModel)]="nouveau.sujet"></label>
          <label>Date de début <input name="debut" type="date" required [(ngModel)]="nouveau.dateDebut"></label>
          <label>Date de fin <input name="fin" type="date" required [min]="nouveau.dateDebut ?? ''" [(ngModel)]="nouveau.dateFin"></label>
          <label>Tuteur en entreprise <small>facultatif</small> <input name="tuteur" maxlength="120" [(ngModel)]="nouveau.tuteurEntreprise"></label>
          <div class="large"><button type="submit" [disabled]="!etudiants.length || api.occupe()">Créer le stage</button></div>
        </form>
      }
      @case ('Demandes') { <app-demandes-admin (traitee)="chargerStats()" /> }
      @default {
        <app-tableau-bord [stats]="stats" (aller)="choisir($event)" />
      }
    }`
})
export class Admin {
  api = inject(Api);
  onglets = ['Tableau de bord', 'Étudiants', 'Enseignants', 'Filières', 'Entreprises', 'Affectations', 'Nouveau stage', 'Demandes'];
  onglet = this.onglets[0];
  stats: any = {}; etudiants: any[] = []; enseignants: any[] = [];
  etudiant = champs(PERSONNE + 'matricule*:Matricule:ET2026005,filiere:Filière,niveau:Niveau:3ème année');
  enseignant = champs(PERSONNE + 'grade:Grade,departement:Département,specialite:Spécialité');
  entreprise = champs('raisonSociale*:Raison sociale,secteurActivite:Secteur,adresse:Adresse,ville:Ville,email:Email,telephone:Téléphone,siteWeb:Site web');

  filiere = champs('nom*:Nom de la filière');
  ngOnInit() { this.choisir(this.onglet); }
  entreprises: any[] = []; private vide() { return { etudiantId: '', entrepriseId: '' }; }
  nouveau: any = this.vide();
  chargerStage() {
    this.api.get('/etudiants/sans-stage', r => this.etudiants = r);
    this.api.get('/entreprises', r => this.entreprises = r);
  }
  affecterStage() {
    this.api.post('/stages', this.nouveau, () => {
      this.nouveau = this.vide();
      this.api.annoncer('Stage créé.');
      this.chargerStage();
    });
  }
  choisir(o: string) {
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
    return `${faits} étudiant${s(faits)} affecté${s(faits)} sur ${total}` + (reste ? `, ${reste} en attente d’encadrant` : '');
  }
  affecter(id: number) {
    this.api.put(`/etudiants/${id}/encadrant/${this.choix[id]}`, () => { delete this.choix[id]; this.api.annoncer('Encadrant affecté.'); this.charger(); this.chargerStats(); });
  }
}
