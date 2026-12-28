import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { DemandesAdmin } from './demande';
import { Champ, Crud } from './crud';

const champs = (liste: string): Champ[] => liste.split(',').map(x => {
  const [cle, libelle] = x.split(':');
  return { cle, libelle };
});
const PERSONNE = 'nom:Nom,prenom:Prénom,email:Email,telephone:Téléphone,';

@Component({
  imports: [Crud, FormsModule, DemandesAdmin],
  template: `
    <div class="onglets">
      @for (o of onglets; track o) { <button [class.actif]="o === onglet" (click)="choisir(o)">{{ o }}</button> }
    </div>
    @switch (onglet) {
      @case ('Étudiants') { <app-crud titre="Étudiants" url="/etudiants" role="ETUDIANT" [champs]="etudiant" /> }
      @case ('Enseignants') { <app-crud titre="Enseignants" url="/enseignants" role="ENSEIGNANT" [champs]="enseignant" /> }
      @case ('Filières') { <app-crud titre="Filières" url="/filieres" [champs]="filiere" /> }
      @case ('Entreprises') { <app-crud titre="Entreprises d’accueil" url="/entreprises" [champs]="entreprise" /> }
      @case ('Affectations') {
        <section class="carte"><h2>Affecter un enseignant à un étudiant</h2>
          <table>
            <tr><th>Étudiant</th><th>Encadrant actuel</th><th>Nouvel encadrant</th></tr>
            @for (e of etudiants; track e.id) {
              <tr><td>{{ e.prenom }} {{ e.nom }}</td><td>{{ e.encadrantNom ?? 'Aucun' }}</td>
                <td><select #s (change)="affecter(e.id, s.value)">
                  <option value="">Choisir…</option>
                  @for (p of enseignants; track p.id) { <option [value]="p.id">{{ p.prenom }} {{ p.nom }}</option> }
                </select></td></tr>
            }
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
      @case ('Demandes') { <app-demandes-admin /> }
      @default {
        <div class="tuiles">
          <div><b>{{ stats.nombreEtudiants }}</b>Étudiants</div>
          <div><b>{{ stats.nombreEnseignants }}</b>Enseignants</div>
          <div><b>{{ stats.nombreEntreprises }}</b>Entreprises</div>
          <div><b>{{ stats.nombreStages }}</b>Stages</div>
          <div><b>{{ stats.etudiantsSansEncadrant }}</b>Sans encadrant</div>
          <div><b>{{ stats.etudiantsSansStage }}</b>Sans stage</div>
        </div>
        <section class="carte"><h2>Stages</h2>
          <table>
            <tr><th>Étudiant</th><th>Sujet</th><th>Entreprise</th><th>Encadrant</th><th>Statut</th><th>Étapes validées</th><th>Avancement déclaré</th></tr>
            @for (s of stages; track s.id) {
              <tr><td>{{ s.etudiantNom }}</td><td>{{ s.sujet }}</td><td>{{ s.entrepriseNom }}</td><td>{{ s.encadrantNom }}</td>
                <td><span class="badge">{{ s.statut }}</span></td><td><progress max="100" [value]="s.tauxAvancement"></progress> {{ s.tauxAvancement }} %</td>
                <td>{{ declare[s.id] === undefined ? 'Aucune déclaration' : declare[s.id] + ' %' }}</td></tr>
            }
          </table>
        </section>
      }
    }`
})
export class Admin {
  private api = inject(Api);
  onglets = ['Tableau de bord', 'Étudiants', 'Enseignants', 'Filières', 'Entreprises', 'Affectations', 'Nouveau stage', 'Demandes'];
  onglet = this.onglets[0];
  stats: any = {}; declare: Record<number, number> = {}; stages: any[] = []; etudiants: any[] = []; enseignants: any[] = [];
  etudiant = champs(PERSONNE + 'matricule:Matricule,filiere:Filière,niveau:Niveau');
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
    if (o === 'Tableau de bord') {
      this.api.get<any>('/statistiques', r => this.stats = r);
      this.api.get('/stages', r => {
        this.stages = r;
        this.declare = {};
        // dernière déclaration de l'étudiant, stage par stage
        r.forEach(s => this.api.get(`/stages/${s.id}/avancements`, liste => {
          const dernier = [...liste].sort((a, b) => b.dateDeclaration.localeCompare(a.dateDeclaration))[0];
          if (dernier) this.declare[s.id] = dernier.pourcentage;
        }));
      });
    }
    if (o === 'Affectations') this.charger();
    if (o === 'Étudiants') {
      this.api.get('/filieres', r => this.etudiant = this.etudiant.map(c =>
        c.cle === 'filiere' ? { ...c, options: r.map(f => f.nom) } : c));
    }
  }
  charger() {
    this.api.get('/etudiants', r => this.etudiants = r);
    this.api.get('/enseignants', r => this.enseignants = r);
  }
  affecter(id: number, ens: string) {
    if (ens) this.api.put(`/etudiants/${id}/encadrant/${ens}`, () => this.charger());
  }
}
