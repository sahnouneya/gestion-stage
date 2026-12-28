import { Component, EventEmitter, Output, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';

@Component({
  selector: 'app-demande',
  imports: [FormsModule],
  template: `
    @if (choix && !choix.aUnStage) {
      <section class="carte"><h2>Proposer mon stage</h2>
        <div class="grille">
          <label>Organisme <select [(ngModel)]="f.entrepriseId">
            @for (e of choix.entreprises; track e.id) { <option [ngValue]="e.id">{{ e.nom }}</option> }
          </select></label>
          <label>Sujet <input [(ngModel)]="f.sujet"></label>
          <label>Description <input [(ngModel)]="f.description"></label>
          <label>Début <input type="date" [(ngModel)]="f.dateDebut"></label>
          <label>Fin <input type="date" [(ngModel)]="f.dateFin"></label>
          <label>Tuteur <input [(ngModel)]="f.tuteurEntreprise"></label>
          <label>Encadrant souhaité <select [(ngModel)]="f.enseignantId">
            @for (p of choix.enseignants; track p.id) { <option [ngValue]="p.id">{{ p.nom }}</option> }
          </select></label>
        </div>
        <button (click)="envoyer()">Envoyer la demande</button>
      </section>
    }
    @if (demandes.length) {
      <section class="carte"><h2>Mes demandes</h2>
        @for (d of demandes; track d.id) { <p>{{ d.sujet }} ({{ d.entreprise }}) <span class="badge">{{ d.statut }}</span> {{ d.motifRefus }}</p> }
      </section>
    }`
})
export class Demande {
  private api = inject(Api);
  choix: any; demandes: any[] = []; f: any = {};

  ngOnInit() { this.charger(); }
  charger() {
    this.api.get<any>('/demandes/choix', r => this.choix = r);
    this.api.get('/demandes/miennes', r => this.demandes = r);
  }
  envoyer() { this.api.post('/demandes', this.f, () => { this.f = {}; this.charger(); }); }
}

@Component({
  selector: 'app-demandes-admin',
  imports: [FormsModule],
  template: `
    <section class="carte liste">
      <div class="titre">
        <div><h2>Demandes de stage</h2><span>Validation des propositions soumises par les étudiants avant ouverture du stage.</span></div>
        <div class="filtres" role="group" aria-label="Filtrer les demandes">
          <button [class.actif]="!traitees" [attr.aria-pressed]="!traitees" (click)="filtrer(false)">En attente ({{ compter(false) }})</button>
          <button [class.actif]="traitees" [attr.aria-pressed]="traitees" (click)="filtrer(true)">Traitées ({{ compter(true) }})</button>
        </div>
      </div>
      <table>
        <thead><tr><th>Étudiant</th><th>Organisme</th><th>Sujet</th><th>Période</th><th>Statut</th><th class="fin">{{ traitees ? 'Motif du refus' : 'Décision' }}</th></tr></thead>
        <tbody>
        @for (d of visibles; track d.id) {
          <tr><td><b>{{ d.etudiant }}</b></td><td>{{ d.entreprise }}</td><td class="sujet">{{ d.sujet }}</td>
            <td class="chiffre">{{ jour(d.dateDebut) }} – {{ jour(d.dateFin) }}</td>
            <td><span class="badge" [class]="d.statut">{{ d.statut }}</span></td>
            <td class="fin">
              @if (traitees) { {{ d.motifRefus || '—' }} } @else {
                <button (click)="ouvrir(d, 'accepter')">Accepter</button>
                <button class="danger" (click)="ouvrir(d, 'refuser')">Refuser</button>
              }</td></tr>
          @if (decision?.id === d.id) {
            <tr class="detail"><td colspan="6">
              @if (decision!.action === 'accepter') {
                <label>Encadrant <select [(ngModel)]="decision!.enseignantId">
                  <option [ngValue]="null">Choisir…</option>
                  @for (p of enseignants; track p.id) { <option [ngValue]="p.id">{{ p.prenom }} {{ p.nom }}{{ p.id === d.enseignantId ? ' (souhaité)' : '' }}</option> }
                </select></label>
                <button [disabled]="!decision!.enseignantId" (click)="approuver()">Confirmer et créer le stage</button>
              } @else {
                <label>Motif du refus <input maxlength="255" placeholder="Visible par l’étudiant" [(ngModel)]="decision!.motif"></label>
                <button class="danger" (click)="refuser()">Confirmer le refus</button>
              }
              <button class="secondaire" (click)="decision = null">Annuler</button></td></tr>
          }
        } @empty { <tr><td colspan="6" class="vide">{{ traitees ? 'Aucune demande traitée.' : 'Aucune demande en attente.' }}</td></tr> }
        </tbody>
      </table>
    </section>`
})
export class DemandesAdmin {
  private api = inject(Api);
  @Output() traitee = new EventEmitter<void>();
  demandes: any[] = []; enseignants: any[] = []; traitees = false;
  decision: { id: number; action: 'accepter' | 'refuser'; enseignantId: number | null; motif: string } | null = null;

  ngOnInit() {
    this.api.get('/enseignants', r => this.enseignants = r);
    this.charger();
  }
  charger() { this.decision = null; this.api.get('/demandes', r => this.demandes = r); }
  filtrer(traitees: boolean) { this.traitees = traitees; this.decision = null; }
  compter(traitees: boolean) { return this.demandes.filter(d => (d.statut !== 'EN_ATTENTE') === traitees).length; }
  get visibles() { return this.demandes.filter(d => (d.statut !== 'EN_ATTENTE') === this.traitees); }
  jour(date?: string) { return date ? date.split('-').reverse().join('/') : '…'; }
  ouvrir(d: any, action: 'accepter' | 'refuser') {
    this.decision = { id: d.id, action, enseignantId: d.enseignantId ?? null, motif: '' };
  }
  private fini = () => { this.charger(); this.traitee.emit(); };
  approuver() {
    const { id, enseignantId } = this.decision!;
    this.api.patch(`/demandes/${id}/approbation?enseignantId=${enseignantId}`, this.fini);
  }
  refuser() {
    const { id, motif } = this.decision!;
    this.api.patch(`/demandes/${id}/refus?motif=${encodeURIComponent(motif)}`, this.fini);
  }
}
