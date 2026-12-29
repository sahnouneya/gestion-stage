import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Statut, jour, libelle } from './commun';

const STATUTS = ['EN_COURS', 'EN_ATTENTE', 'TERMINE', 'VALIDE', 'ANNULE'];

@Component({
  selector: 'app-tableau-bord',
  imports: [FormsModule, Statut],
  template: `
    <div class="entete">
      <div><h2>Vue globale des stages</h2><p>Année universitaire 2026/2027{{ filieres }}</p></div>
      <button (click)="aller.emit('Nouveau stage')">Nouveau stage</button>
    </div>

    <dl class="chiffres">
      <div><dt>Étudiants</dt><dd>{{ stats.nombreEtudiants }}</dd></div>
      <div><dt>Enseignants</dt><dd>{{ stats.nombreEnseignants }}</dd></div>
      <div><dt>Entreprises</dt><dd>{{ stats.nombreEntreprises }}</dd></div>
      <div><dt>Stages</dt><dd>{{ stats.nombreStages }}</dd></div>
      <div [class.alerte]="stats.etudiantsSansEncadrant"><dt>Sans encadrant</dt><dd>{{ stats.etudiantsSansEncadrant }}</dd></div>
      <div [class.alerte]="stats.etudiantsSansStage"><dt>Sans stage</dt><dd>{{ stats.etudiantsSansStage }}</dd></div>
    </dl>

    <div class="duo">
      <section class="carte">
        <h3>Avancement de la promotion</h3>
        <p class="resume"><b>{{ arrondi(stats.tauxMoyenAvancement) }} %</b> des étapes validées en moyenne</p>
        <div class="barre" aria-hidden="true">
          @for (g of groupes; track g.statut) { <span [class]="g.statut" [style.flex-grow]="g.stages.length"></span> }
        </div>
        <ul class="suite">
          @for (g of groupes; track g.statut) {
            <li><app-statut [valeur]="g.statut" /><div><span>{{ g.noms }}</span></div><b>{{ g.stages.length }}</b></li>
          } @empty { <li class="vide">Aucun stage enregistré.</li> }
        </ul>
        @if (entreprises.length) { <p class="note">Organismes : {{ entreprises.join(', ') }}</p> }
      </section>

      <section class="carte">
        <h3>À traiter</h3>
        <ul class="suite">
          @for (e of aTraiter; track e.id) {
            <li><div><b>{{ e.prenom }} {{ e.nom }}</b><span>{{ e.manque }}</span></div>
              <button class="lien" [attr.aria-label]="e.action + ' ' + e.prenom + ' ' + e.nom" (click)="aller.emit(e.onglet)">{{ e.action }}</button></li>
          }
          @if (demandes) {
            <li><div><b>{{ demandes }} {{ demandes > 1 ? 'demandes de stage' : 'demande de stage' }}</b><span>À valider ou refuser</span></div>
              <button class="lien" (click)="aller.emit('Demandes')">Examiner</button></li>
          }
          @if (enAttente.length) {
            <li><div><b>{{ enAttente.length }} {{ enAttente.length > 1 ? 'stages' : 'stage' }} en attente d’ouverture</b><span>{{ noms(enAttente) }}</span></div></li>
          }
          @if (!aTraiter.length && !demandes && !enAttente.length) { <li class="vide">Rien à signaler.</li> }
        </ul>
      </section>
    </div>

    <section class="carte tableau">
      <div class="titre">
        <h3>Stages</h3>
        <div class="filtres" role="group" aria-label="Filtrer par statut">
          <button [class.actif]="!filtre" [attr.aria-pressed]="!filtre" (click)="filtre = ''">Tous ({{ stages.length }})</button>
          @for (g of groupes; track g.statut) {
            <button [class.actif]="filtre === g.statut" [attr.aria-pressed]="filtre === g.statut" (click)="filtre = g.statut">{{ libelle(g.statut) }} ({{ g.stages.length }})</button>
          }
        </div>
        <label class="recherche"><svg class="ico" aria-hidden="true"><use href="icones.svg#loupe" /></svg>
          <input type="search" placeholder="Étudiant, sujet, entreprise" aria-label="Rechercher un stage" [(ngModel)]="recherche"></label>
      </div>
      <table>
        <thead><tr><th>Étudiant</th><th>Sujet</th><th>Entreprise</th><th>Encadrant</th><th>Statut</th><th>Étapes validées</th><th>Déclaré</th><th class="fin"><span class="invisible">Détails</span></th></tr></thead>
        <tbody>
          @for (s of visibles; track s.id) {
            <tr>
              <td><b>{{ s.etudiantNom }}</b></td><td class="texte">{{ s.sujet }}</td><td>{{ s.entrepriseNom }}</td><td [class.vide]="!s.encadrantNom">{{ s.encadrantNom ?? 'Aucun' }}</td>
              <td><app-statut [valeur]="s.statut" /></td>
              <td><progress max="100" [value]="s.tauxAvancement"></progress> {{ s.tauxAvancement }} %</td>
              <td [class.vide]="declare[s.id] === undefined">{{ declare[s.id] === undefined ? '–' : declare[s.id] + ' %' }}</td>
              <td class="fin"><button class="lien" [attr.aria-label]="'Détails du stage de ' + s.etudiantNom" [attr.aria-expanded]="ouvert === s.id"
                (click)="ouvert = ouvert === s.id ? null : s.id">{{ ouvert === s.id ? 'Fermer' : 'Détails' }}</button></td>
            </tr>
            @if (ouvert === s.id) {
              <tr class="detail"><td colspan="8"><dl>
                <div><dt>Période</dt><dd>{{ jour(s.dateDebut) }} au {{ jour(s.dateFin) }}</dd></div>
                <div><dt>Tuteur</dt><dd>{{ s.tuteurEntreprise || 'Non renseigné' }}</dd></div>
                @if (s.description) { <div><dt>Description</dt><dd>{{ s.description }}</dd></div> }</dl></td></tr>
            }
          } @empty { <tr><td colspan="8" class="vide">Aucun stage à afficher.</td></tr> }
        </tbody>
      </table>
    </section>`
})
export class TableauBord {
  private api = inject(Api); jour = jour; libelle = libelle;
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
      this.groupes = STATUTS
        .map(statut => ({ statut, stages: r.filter(s => s.statut === statut) }))
        .filter(g => g.stages.length)
        .map(g => ({ ...g, noms: this.noms(g.stages) }));
      // dernière déclaration de l'étudiant, stage par stage
      r.forEach(s => this.api.get(`/stages/${s.id}/avancements`, liste => {
        const dernier = [...liste].sort((a, b) => b.dateDeclaration.localeCompare(a.dateDeclaration))[0];
        if (dernier) this.declare[s.id] = dernier.pourcentage;
      }));
    });
    this.api.get('/etudiants', r => {
      this.sansEncadrant = r.filter(e => !e.encadrantId);
      const noms = [...new Set(r.map(e => e.filiere).filter(Boolean))];
      this.filieres = noms.length ? `, ${noms.length > 1 ? 'filières' : 'filière'} ${noms.join(', ')}` : '';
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
        action: 'Affecter', onglet: 'Affectations'
      })),
      ...this.sansStage.filter(e => !sansEncadrant.has(e.id)).map(e => ({
        ...e, manque: 'Sans stage', action: 'Créer un stage', onglet: 'Nouveau stage'
      }))
    ];
  }
  get visibles() {
    const q = this.recherche.trim().toLowerCase();
    return this.stages.filter(s => (!this.filtre || s.statut === this.filtre)
      && [s.etudiantNom, s.sujet, s.entrepriseNom, s.encadrantNom].join(' ').toLowerCase().includes(q));
  }
}
