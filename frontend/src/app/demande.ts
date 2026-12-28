import { Component, inject } from '@angular/core';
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
  template: `
    <section class="carte"><h2>Demandes de stage</h2>
      <table>
        <tr><th>Étudiant</th><th>Organisme</th><th>Sujet</th><th>Période</th><th>Statut</th><th>Décision</th></tr>
        @for (d of demandes; track d.id) {
          <tr><td>{{ d.etudiant }}</td><td>{{ d.entreprise }}</td><td>{{ d.sujet }}</td><td>{{ d.dateDebut }} au {{ d.dateFin }}</td>
            <td><span class="badge">{{ d.statut }}</span></td>
            <td>@if (d.statut === 'EN_ATTENTE') {
              <select #s><option value="">Encadrant…</option>
                @for (p of enseignants; track p.id) { <option [value]="p.id" [selected]="p.id === d.enseignantId">{{ p.prenom }} {{ p.nom }}</option> }
              </select>
              <button (click)="approuver(d.id, s.value)">Approuver</button>
              <input placeholder="Motif du refus" #m>
              <button class="danger" (click)="refuser(d.id, m.value)">Refuser</button>
            }</td></tr>
        }
      </table>
    </section>`
})
export class DemandesAdmin {
  private api = inject(Api);
  demandes: any[] = []; enseignants: any[] = [];

  ngOnInit() {
    this.api.get('/enseignants', r => this.enseignants = r);
    this.charger();
  }
  charger() { this.api.get('/demandes', r => this.demandes = r); }
  approuver(id: number, ens: string) {
    this.api.patch(`/demandes/${id}/approbation${ens ? '?enseignantId=' + ens : ''}`, () => this.charger());
  }
  refuser(id: number, motif: string) {
    this.api.patch(`/demandes/${id}/refus?motif=${encodeURIComponent(motif)}`, () => this.charger());
  }
}
