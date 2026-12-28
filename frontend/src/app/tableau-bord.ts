import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';

const LIBELLES: Record<string, string> = {
  EN_COURS: 'En cours', EN_ATTENTE: 'En attente', TERMINE: 'Terminés', VALIDE: 'Validés', ANNULE: 'Annulés'
};

@Component({
  selector: 'app-tableau-bord',
  imports: [FormsModule],
  template: `
    <div class="entete">
      <div><h2>Vue globale des stages</h2><span>Synthèse de l’année universitaire 2026/2027{{ filieres }}.</span></div>
      <button (click)="aller.emit('Nouveau stage')"><svg class="ico"><use href="icones.svg#plus" /></svg> Nouveau stage</button>
    </div>

    <div class="tuiles">
      <div><span>Étudiants</span><i><svg class="ico"><use href="icones.svg#etudiant" /></svg></i><b>{{ stats.nombreEtudiants }}</b><small>Inscrits actifs</small></div>
      <div><span>Enseignants</span><i><svg class="ico"><use href="icones.svg#personne" /></svg></i><b>{{ stats.nombreEnseignants }}</b><small>Encadrants</small></div>
      <div><span>Entreprises</span><i><svg class="ico"><use href="icones.svg#entreprise" /></svg></i><b>{{ stats.nombreEntreprises }}</b><small>Organismes d’accueil</small></div>
      <div><span>Stages</span><i><svg class="ico"><use href="icones.svg#stage" /></svg></i><b>{{ stats.nombreStages }}</b><small>Dossiers en suivi</small></div>
      <div [class.attention]="stats.etudiantsSansEncadrant"><span>Sans encadrant</span><i><svg class="ico"><use href="icones.svg#sans-encadrant" /></svg></i><b>{{ stats.etudiantsSansEncadrant }}</b><small>{{ stats.etudiantsSansEncadrant ? 'Affectation requise' : 'Tous affectés' }}</small></div>
      <div [class.urgent]="stats.etudiantsSansStage"><span>Sans stage</span><i><svg class="ico"><use href="icones.svg#alerte" /></svg></i><b>{{ stats.etudiantsSansStage }}</b><small>{{ stats.etudiantsSansStage ? 'À placer' : 'Tous placés' }}</small></div>
    </div>

    <div class="duo">
      <section class="carte">
        <div class="titre">
          <div><h3>Avancement global de la promotion</h3><span>Répartition {{ stages.length > 1 ? 'des ' + stages.length + ' stages' : 'des stages' }} et progression moyenne des étapes validées</span></div>
          <span class="puce"><svg class="ico"><use href="icones.svg#tendance" /></svg> {{ arrondi(stats.tauxMoyenAvancement) }} % moyen</span>
        </div>
        <div class="barre">
          @for (g of groupes; track g.statut) { <span [class]="g.statut" [style.flex-grow]="g.stages.length"></span> }
        </div>
        <div class="legende">
          @for (g of groupes; track g.statut) {
            <div><i [class]="g.statut"></i><b>{{ g.stages.length }} {{ g.libelle }} ({{ g.part }} %)</b><span>{{ g.statut === 'EN_ATTENTE' ? 'Démarrage prévu' : g.noms }}</span></div>
          }
          @if (entreprises.length) {
            <div><i></i><b>{{ entreprises.length }} {{ entreprises.length > 1 ? 'Entreprises' : 'Entreprise' }}</b><span>{{ entreprises.join(', ') }}</span></div>
          }
        </div>
      </section>

      <section class="carte">
        <div class="titre"><h3>Points d’attention</h3>
          @if (nombreActions) { <span class="puce attention">{{ nombreActions }} {{ nombreActions > 1 ? 'actions' : 'action' }}</span> }
        </div>
        @for (e of aTraiter; track e.id) {
          <div class="alerte attention"><svg class="ico"><use href="icones.svg#sans-encadrant" /></svg>
            <div><b>{{ e.prenom }} {{ e.nom }} — {{ e.manque }}</b><span>{{ e.conseil }}</span></div>
            <button class="lien" (click)="aller.emit(e.onglet)">Affecter →</button></div>
        }
        @if (enAttente.length) {
          <div class="alerte"><svg class="ico"><use href="icones.svg#horloge" /></svg>
            <div><b>{{ enAttente.length }} {{ enAttente.length > 1 ? 'stages' : 'stage' }} en attente d’ouverture</b><span>{{ noms(enAttente) }}{{ aucunDebut ? ' à 0 %' : '' }}</span></div>
            <button class="lien discret" (click)="aller.emit('Demandes')">{{ demandes }} {{ demandes > 1 ? 'demandes' : 'demande' }}</button></div>
        }
        @if (demandes && !enAttente.length) {
          <div class="alerte"><svg class="ico"><use href="icones.svg#stage" /></svg>
            <div><b>{{ demandes }} {{ demandes > 1 ? 'demandes' : 'demande' }} de stage à traiter</b><span>Proposées par les étudiants</span></div>
            <button class="lien" (click)="aller.emit('Demandes')">Traiter →</button></div>
        }
        @if (!nombreActions) { <span class="vide">Rien à signaler.</span> }
      </section>
    </div>

    <section class="carte liste">
      <div class="titre">
        <h3>Stages <span class="puce neutre">{{ stages.length }} {{ stages.length > 1 ? 'dossiers' : 'dossier' }}</span></h3>
        <div class="filtres" role="group" aria-label="Filtrer par statut">
          <button [class.actif]="!filtre" [attr.aria-pressed]="!filtre" (click)="filtre = ''">Tous</button>
          @for (g of groupes; track g.statut) {
            <button [class.actif]="filtre === g.statut" [attr.aria-pressed]="filtre === g.statut" (click)="filtre = g.statut">{{ g.libelle }}</button>
          }
        </div>
        <label class="recherche"><svg class="ico"><use href="icones.svg#loupe" /></svg>
          <input type="search" placeholder="Rechercher étudiant, sujet…" aria-label="Rechercher un stage" [(ngModel)]="recherche"></label>
      </div>
      <table>
        <thead><tr><th>Étudiant</th><th>Sujet</th><th>Entreprise</th><th>Encadrant</th><th>Statut</th><th>Étapes validées</th><th>Avancement déclaré</th><th>Actions</th></tr></thead>
        <tbody>
          @for (s of visibles; track s.id) {
            <tr>
              <td><b>{{ s.etudiantNom }}</b></td><td>{{ s.sujet }}</td><td>{{ s.entrepriseNom }}</td><td>{{ s.encadrantNom ?? 'Aucun' }}</td>
              <td><span class="badge" [class]="s.statut">{{ s.statut }}</span></td>
              <td class="taux"><progress max="100" [value]="s.tauxAvancement"></progress> <span class="chiffre">{{ s.tauxAvancement }} %</span></td>
              <td>@if (declare[s.id] === undefined) { Aucune déclaration } @else { <b class="chiffre">{{ declare[s.id] }} %</b> }</td>
              <td><button class="rond" [attr.aria-label]="'Détails du stage de ' + s.etudiantNom" [attr.aria-expanded]="ouvert === s.id"
                (click)="ouvert = ouvert === s.id ? null : s.id"><svg class="ico"><use href="icones.svg#oeil" /></svg></button></td>
            </tr>
            @if (ouvert === s.id) {
              <tr class="detail"><td colspan="8"><b>Période :</b> {{ s.dateDebut }} au {{ s.dateFin }} · <b>Tuteur :</b> {{ s.tuteurEntreprise || 'Non renseigné' }}
                @if (s.description) { <br><b>Description :</b> {{ s.description }} }</td></tr>
            }
          } @empty { <tr><td colspan="8" class="vide">Aucun stage à afficher.</td></tr> }
        </tbody>
      </table>
    </section>`
})
export class TableauBord {
  private api = inject(Api);
  @Input() stats: any = {};
  @Output() aller = new EventEmitter<string>();

  stages: any[] = []; groupes: any[] = []; enAttente: any[] = [];
  declare: Record<number, number> = {};
  filieres = ''; arrondi = (n?: number) => Math.round(n ?? 0);
  sansEncadrant: any[] = []; sansStage: any[] = []; demandes = 0;
  filtre = ''; recherche = ''; ouvert: number | null = null;

  ngOnInit() {
    this.api.get('/stages', r => {
      this.stages = r;
      this.enAttente = r.filter(s => s.statut === 'EN_ATTENTE');
      this.groupes = Object.keys(LIBELLES)
        .map(statut => ({ statut, libelle: LIBELLES[statut], stages: r.filter(s => s.statut === statut) }))
        .filter(g => g.stages.length)
        .map(g => ({ ...g, part: Math.round(g.stages.length * 100 / r.length), noms: this.noms(g.stages) }));
      // dernière déclaration de l'étudiant, stage par stage
      r.forEach(s => this.api.get(`/stages/${s.id}/avancements`, liste => {
        const dernier = [...liste].sort((a, b) => b.dateDeclaration.localeCompare(a.dateDeclaration))[0];
        if (dernier) this.declare[s.id] = dernier.pourcentage;
      }));
    });
    this.api.get('/etudiants', r => {
      this.sansEncadrant = r.filter(e => !e.encadrantId);
      const noms = [...new Set(r.map(e => e.filiere).filter(Boolean))];
      this.filieres = noms.length ? ` — ${noms.length > 1 ? 'Filières' : 'Filière'} ${noms.join(', ')}` : '';
    });
    this.api.get('/etudiants/sans-stage', r => this.sansStage = r);
    this.api.get('/demandes', r => this.demandes = r.filter(d => d.statut === 'EN_ATTENTE').length);
  }

  noms(stages: any[]) {
    const reste = stages.length - 3;
    const noms = stages.slice(0, 3).map(s => s.etudiantNom);
    if (reste > 0) return `${noms.join(', ')} et ${reste} de plus`;
    return noms.length > 1 ? `${noms.slice(0, -1).join(', ')} et ${noms.at(-1)}` : noms.join('');
  }
  get aucunDebut() { return this.enAttente.every(s => !s.tauxAvancement); }
  get entreprises() {
    return Object.entries(this.stats.stagesParEntreprise ?? {}).filter(([, n]) => n).map(([nom, n]) => `${nom} (${n})`);
  }
  /** Une ligne par étudiant, même s'il lui manque à la fois un encadrant et un stage. */
  get aTraiter() {
    const sansStage = new Set(this.sansStage.map(e => e.id));
    const sansEncadrant = new Set(this.sansEncadrant.map(e => e.id));
    return [
      ...this.sansEncadrant.map(e => ({
        ...e, manque: sansStage.has(e.id) ? 'Sans encadrant ni stage' : 'Sans encadrant',
        conseil: 'Affectation requise dans le module Affectations', onglet: 'Affectations'
      })),
      ...this.sansStage.filter(e => !sansEncadrant.has(e.id)).map(e => ({
        ...e, manque: 'Sans stage', conseil: 'Stage à créer dans Nouveau stage', onglet: 'Nouveau stage'
      }))
    ];
  }
  get nombreActions() { return this.aTraiter.length + (this.enAttente.length || this.demandes ? 1 : 0); }
  get visibles() {
    const q = this.recherche.trim().toLowerCase();
    return this.stages.filter(s => (!this.filtre || s.statut === this.filtre)
      && [s.etudiantNom, s.sujet, s.entrepriseNom, s.encadrantNom].join(' ').toLowerCase().includes(q));
  }
}
