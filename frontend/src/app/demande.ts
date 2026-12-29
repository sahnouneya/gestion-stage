import { Component, EventEmitter, Output, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Statut, Volet, jour } from './commun';

@Component({
  selector: 'app-demande',
  imports: [FormsModule, Statut],
  template: `
    @if (choix && !choix.aUnStage) {
      <div class="entete"><div><h2>Mon stage</h2>
        <p>{{ enAttente ? 'Votre demande est en cours d’examen par l’administration.' : 'Proposez un stage. Il sera ouvert après validation par l’administration.' }}</p></div></div>
      @if (!enAttente) {
        <form class="carte fiche" ngNativeValidate (ngSubmit)="envoyer()">
          <label class="large">Sujet <input name="sujet" required maxlength="200" [(ngModel)]="f.sujet"></label>
          <label class="large">Description <small>facultatif</small> <textarea name="description" rows="3" maxlength="2000" [(ngModel)]="f.description"></textarea></label>
          <label>Organisme d’accueil <select name="entreprise" required [(ngModel)]="f.entrepriseId">
            <option value="">Choisir</option>
            @for (e of choix.entreprises; track e.id) { <option [ngValue]="e.id">{{ e.nom }}</option> }
          </select></label>
          <label>Tuteur en entreprise <small>facultatif</small> <input name="tuteur" maxlength="120" [(ngModel)]="f.tuteurEntreprise"></label>
          <label>Date de début <input name="debut" type="date" required [(ngModel)]="f.dateDebut"></label>
          <label>Date de fin <input name="fin" type="date" required [min]="f.dateDebut ?? ''" [(ngModel)]="f.dateFin"></label>
          <label>Encadrant souhaité <small>facultatif</small> <select name="encadrant" [(ngModel)]="f.enseignantId">
            <option value="">Sans préférence</option>
            @for (p of choix.enseignants; track p.id) { <option [ngValue]="p.id">{{ p.nom }}</option> }
          </select></label>
          <div class="large"><button type="submit" [disabled]="api.occupe()">Envoyer la demande</button></div>
        </form>
      }
    }
    @if (demandes.length) {
      <section class="carte"><h3>Mes demandes</h3>
        <ul class="suite">
        @for (d of demandes; track d.id) {
          <li><div><b>{{ d.sujet }}</b><span>{{ d.entreprise }}, du {{ jour(d.dateDebut) }} au {{ jour(d.dateFin) }}</span>
            @if (d.motifRefus) { <span>Motif du refus : {{ d.motifRefus }}</span> }</div>
            <app-statut [valeur]="d.statut" /></li>
        }
        </ul>
      </section>
    }`
})
export class Demande {
  api = inject(Api); jour = jour;
  choix: any; demandes: any[] = []; f: any = this.vide();

  private vide() { return { entrepriseId: '', enseignantId: '' }; }
  get enAttente() { return this.demandes.some(d => d.statut === 'EN_ATTENTE'); }
  ngOnInit() { this.charger(); }
  charger() {
    this.api.get<any>('/demandes/choix', r => this.choix = r);
    this.api.get('/demandes/miennes', r => this.demandes = r);
  }
  envoyer() { this.api.post('/demandes', { ...this.f, enseignantId: this.f.enseignantId || null }, () => { this.f = this.vide(); this.api.annoncer('Demande envoyée.'); this.charger(); }); }
}

@Component({
  selector: 'app-demandes-admin',
  imports: [FormsModule, Statut, Volet],
  template: `
    <div class="entete">
      <div><h2>Demandes de stage</h2><p>Propositions des étudiants à valider avant l’ouverture du stage</p></div>
      <div class="filtres" role="group" aria-label="Filtrer les demandes">
        <button [class.actif]="!traitees" [attr.aria-pressed]="!traitees" (click)="traitees = false">En attente ({{ compter(false) }})</button>
        <button [class.actif]="traitees" [attr.aria-pressed]="traitees" (click)="traitees = true">Traitées ({{ compter(true) }})</button>
      </div>
    </div>
    <section class="carte tableau">
      <table>
        <thead><tr><th>Étudiant</th><th>Sujet</th><th>Organisme</th><th>Période</th><th>Statut</th><th [class.fin]="!traitees">{{ traitees ? 'Motif du refus' : 'Décision' }}</th></tr></thead>
        <tbody>
        @for (d of visibles; track d.id) {
          <tr><td><b>{{ d.etudiant }}</b></td><td class="texte">{{ d.sujet }}</td><td>{{ d.entreprise }}</td>
            <td>{{ jour(d.dateDebut) }} au {{ jour(d.dateFin) }}</td>
            <td><app-statut [valeur]="d.statut" /></td>
            @if (traitees) { <td class="texte" [class.vide]="!d.motifRefus">{{ d.motifRefus || '–' }}</td> } @else {
              <td class="fin"><button class="lien" (click)="ouvrir(d, 'accepter')">Accepter</button>
                <button class="lien danger" (click)="ouvrir(d, 'refuser')">Refuser</button></td> }</tr>
        } @empty { <tr><td colspan="6" class="vide">{{ traitees ? 'Aucune demande traitée.' : 'Aucune demande en attente.' }}</td></tr> }
        </tbody>
      </table>
    </section>
    @if (decision; as x) {
      @if (x.action === 'accepter') {
        <app-volet titre="Accepter la demande" [precision]="x.demande.etudiant + ' : ' + x.demande.sujet" action="Créer le stage" (valider)="approuver()" (fermer)="decision = null">
          <label>Encadrant <select required [(ngModel)]="x.enseignantId">
            <option [ngValue]="null" value="">Choisir</option>
            @for (p of enseignants; track p.id) { <option [ngValue]="p.id">{{ p.prenom }} {{ p.nom }}{{ p.id === x.demande.enseignantId ? ' (souhaité)' : '' }}</option> }
          </select></label>
        </app-volet>
      } @else {
        <app-volet titre="Refuser la demande" [precision]="x.demande.etudiant + ' : ' + x.demande.sujet" action="Refuser" [danger]="true" (valider)="refuser()" (fermer)="decision = null">
          <label>Motif du refus <small>visible par l’étudiant</small> <textarea rows="4" maxlength="255" [(ngModel)]="x.motif"></textarea></label>
        </app-volet>
      }
    }`
})
export class DemandesAdmin {
  private api = inject(Api); jour = jour;
  @Output() traitee = new EventEmitter<void>();
  demandes: any[] = []; enseignants: any[] = []; traitees = false;
  decision: { demande: any; action: 'accepter' | 'refuser'; enseignantId: number | null; motif: string } | null = null;

  ngOnInit() {
    this.api.get('/enseignants', r => this.enseignants = r);
    this.charger();
  }
  charger() { this.decision = null; this.api.get('/demandes', r => this.demandes = r); }
  compter(traitees: boolean) { return this.demandes.filter(d => (d.statut !== 'EN_ATTENTE') === traitees).length; }
  get visibles() { return this.demandes.filter(d => (d.statut !== 'EN_ATTENTE') === this.traitees); }
  ouvrir(demande: any, action: 'accepter' | 'refuser') {
    this.decision = { demande, action, enseignantId: demande.enseignantId ?? null, motif: '' };
  }
  private fini = (texte: string) => () => { this.api.annoncer(texte); this.charger(); this.traitee.emit(); };
  approuver() {
    const { demande, enseignantId } = this.decision!;
    if (!enseignantId) { this.api.erreur.set('Choisissez un encadrant.'); return; }
    this.api.patch(`/demandes/${demande.id}/approbation?enseignantId=${enseignantId}`, this.fini('Stage créé.'));
  }
  refuser() {
    const { demande, motif } = this.decision!;
    this.api.patch(`/demandes/${demande.id}/refus?motif=${encodeURIComponent(motif)}`, this.fini('Demande refusée.'));
  }
}
