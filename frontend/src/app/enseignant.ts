import { Component, inject } from '@angular/core';
import { Api } from './api';
import { Auth } from './auth';

@Component({
  template: `
    <section class="carte"><h2>Étudiants affectés</h2>
      <table>
        <tr><th>Étudiant</th><th>Matricule</th><th>Filière</th><th>Email</th></tr>
        @for (e of etudiants; track e.id) { <tr><td>{{ e.prenom }} {{ e.nom }}</td><td>{{ e.matricule }}</td><td>{{ e.filiere }}</td><td>{{ e.email }}</td></tr> }
      </table>
    </section>
    <section class="carte"><h2>Étapes à valider</h2>
    @for (e of etapes; track e.id) {
      <p>Stage {{ e.stageId }} : {{ e.titre }}
        <button (click)="decider(e.id, 'validation')">Valider</button>
        <button (click)="decider(e.id, 'rejet')">Rejeter</button></p>
    } @empty { <p>Aucune étape en attente.</p> }
    </section>
    <section class="carte"><h2>Mes étudiants en stage</h2>
    @for (s of stages; track s.id) {
      <h3>{{ s.etudiantNom }} : {{ s.sujet }} ({{ s.tauxAvancement }} %)</h3>
      <select #y><option value="OBSERVATION">Observation</option><option value="RECOMMANDATION">Recommandation</option></select>
      <input placeholder="Votre texte" #o>
      <button (click)="observer(s.id, o.value, y.value); o.value = ''">Ajouter</button><br>
      <input type="datetime-local" #d> <input placeholder="Lieu" #l>
      <button (click)="planifier(s.id, d.value, l.value)">Planifier une réunion</button>
    }
    </section>
    <section class="carte"><h2>Réunions de suivi</h2>
    @for (r of reunions; track r.id) {
        <p>Stage {{ r.stageId }} <span class="badge">{{ r.statut }}</span><br>
          <input type="datetime-local" [value]="r.dateReunion.slice(0, 16)" #rd [attr.aria-label]="'Date'">
          <input [value]="r.lieu ?? ''" #rl placeholder="Lieu">
          <input [value]="r.compteRendu ?? ''" #rc placeholder="Compte rendu">
          <button class="secondaire" (click)="modifier(r, rd.value, rl.value, rc.value)">Modifier</button>
          <button (click)="action(r.id, 'realisee?compteRendu=' + encoder(rc.value))">Réalisée</button>
          <button class="secondaire" (click)="action(r.id, 'annulation')">Annuler la réunion</button>
          <button class="danger" (click)="supprimer(r.id)">Supprimer</button></p>
      }
    </section>
    `
})
export class Enseignant {
  private api = inject(Api);
  private id = inject(Auth).session()!.id;
  etapes: any[] = []; etudiants: any[] = []; encoder = encodeURIComponent; stages: any[] = []; reunions: any[] = [];

  ngOnInit() { this.charger(); }
  charger() {
    const base = `/enseignants/${this.id}`;
    this.api.get(`${base}/etapes-en-attente`, r => this.etapes = r);
    this.api.get(`${base}/stages`, r => this.stages = r);
    this.api.get(`${base}/etudiants`, r => this.etudiants = r);
    this.api.get(`${base}/reunions`, r => this.reunions = r);
  }
  decider(etape: number, action: string) {
    this.api.patch(`/etapes/${etape}/${action}`, () => this.charger());
  }
  modifier(r: any, dateReunion: string, lieu: string, compteRendu: string) {
    this.api.put(`/reunions/${r.id}`, () => this.charger(), { dateReunion, lieu, compteRendu, ordreDuJour: r.ordreDuJour });
  }
  action(id: number, action: string) { this.api.patch(`/reunions/${id}/${action}`, () => this.charger()); }
  supprimer(id: number) { this.api.delete(`/reunions/${id}`, () => this.charger()); }
  observer(stage: number, contenu: string, type: string) {
    this.api.post(`/stages/${stage}/observations`, { contenu, type }, () => this.charger());
  }
  planifier(stage: number, date: string, lieu: string) {
    this.api.post(`/stages/${stage}/reunions`, { dateReunion: date || null, lieu }, () => this.charger());
  }
}
