import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Auth } from './auth';
import { Statut, Volet, estClos, moment } from './commun';

@Component({
  imports: [FormsModule, Statut, Volet],
  template: `
    <nav class="onglets" aria-label="Espace enseignant">
      @for (o of onglets; track o) { <button [class.actif]="o === onglet" [attr.aria-current]="o === onglet ? 'page' : null" (click)="onglet = o; api.erreur.set('')">{{ o }}
        @if (o === 'Suivi' && etapes.length) { <span class="compteur">{{ etapes.length }}</span> }</button> }
    </nav>
    @switch (onglet) {
      @case ('Suivi') {
        <div class="entete"><div><h2>Suivi des stages</h2><p>{{ stages.length }} {{ stages.length > 1 ? 'stages encadrés' : 'stage encadré' }}</p></div></div>
        <section class="carte"><h3>Étapes à valider</h3>
          <ul class="suite">
          @for (e of etapes; track e.id) {
            <li><div><b>{{ e.titre }}</b><span>{{ stage(e.stageId)?.etudiantNom }}, {{ stage(e.stageId)?.sujet }}</span></div>
              <div class="actions"><button class="secondaire" (click)="ouvrir('rejet', e)">Demander une reprise</button>
                <button (click)="ouvrir('validation', e)">Valider</button></div></li>
          } @empty { <li class="vide">Aucune étape en attente de validation.</li> }
          </ul>
        </section>
        <section class="carte tableau"><h3>Stages encadrés</h3>
          <table>
            <thead><tr><th>Étudiant</th><th>Sujet</th><th>Entreprise</th><th>Statut</th><th>Étapes validées</th><th class="fin"><span class="invisible">Actions</span></th></tr></thead>
            <tbody>
            @for (s of stages; track s.id) {
              <tr><td><b>{{ s.etudiantNom }}</b></td><td class="texte">{{ s.sujet }}</td><td>{{ s.entrepriseNom }}</td><td><app-statut [valeur]="s.statut" /></td>
                <td><progress max="100" [value]="s.tauxAvancement"></progress> {{ s.tauxAvancement }} %</td>
                <td class="fin">@if (!estClos(s.statut)) {
                  <button class="lien" (click)="ouvrir('observation', s)">Ajouter une observation</button>
                  <button class="lien" (click)="ouvrir('planification', s)">Planifier une réunion</button> }</td></tr>
            } @empty { <tr><td colspan="6" class="vide">Aucun stage encadré pour le moment.</td></tr> }
            </tbody>
          </table>
        </section>
      }
      @case ('Réunions') {
        <div class="entete"><div><h2>Réunions de suivi</h2><p>Pour planifier une réunion, choisissez un stage dans l’onglet Suivi</p></div></div>
        @for (g of agenda; track g.titre) {
          <section class="carte"><h3>{{ g.titre }}</h3>
            <ul class="suite">
            @for (r of g.reunions; track r.id) {
              <li><div><b>{{ moment(r.dateReunion) }}</b>
                  <span>{{ stage(r.stageId)?.etudiantNom }}@if (r.lieu) {, @if (estLien(r.lieu)) { <a [href]="r.lieu" target="_blank" rel="noopener">visioconférence</a> } @else { {{ r.lieu }} } }</span>
                  @if (r.ordreDuJour) { <span>Ordre du jour : {{ r.ordreDuJour }}</span> }
                  @if (r.compteRendu) { <span>Compte rendu : {{ r.compteRendu }}</span> }</div>
                <app-statut [valeur]="r.statut" />
                <div class="actions">
                  @if (!estClos(stage(r.stageId)?.statut)) {
                    @if (r.statut === 'PLANIFIEE') { <button class="lien" (click)="ouvrir('cloture', r)">Rédiger le compte rendu</button> }
                    @if (r.statut !== 'ANNULEE') { <button class="lien" (click)="ouvrir('reunion', r)">Modifier</button> }
                    @if (r.statut === 'PLANIFIEE') { <button class="lien" (click)="annuler(r)">Annuler</button> }
                    <button class="lien danger" (click)="supprimer(r)">Supprimer</button>
                  }</div></li>
            } @empty { <li class="vide">Aucune réunion.</li> }
            </ul>
          </section>
        }
      }
      @default {
        <div class="entete"><div><h2>Mes étudiants</h2><p>{{ etudiants.length }} {{ etudiants.length > 1 ? 'étudiants affectés' : 'étudiant affecté' }}</p></div></div>
        <section class="carte tableau">
          <table>
            <thead><tr><th>Étudiant</th><th>Matricule</th><th>Filière</th><th>Niveau</th><th>Email</th></tr></thead>
            <tbody>
            @for (e of etudiants; track e.id) { <tr><td><b>{{ e.prenom }} {{ e.nom }}</b></td><td>{{ e.matricule }}</td><td>{{ e.filiere }}</td><td>{{ e.niveau }}</td><td><a [href]="'mailto:' + e.email">{{ e.email }}</a></td></tr> }
            @empty { <tr><td colspan="5" class="vide">Aucun étudiant affecté pour le moment.</td></tr> }
            </tbody>
          </table>
        </section>
      }
    }
    @if (saisie; as x) {
      <app-volet [titre]="titres[x.type][0]" [action]="titres[x.type][1]" [precision]="x.precision" (valider)="valider()" (fermer)="saisie = null">
        @switch (x.type) {
          @case ('observation') {
            <label>Type <select [(ngModel)]="x.nature"><option value="OBSERVATION">Observation</option><option value="RECOMMANDATION">Recommandation</option></select></label>
            <label>Texte <small>visible par l’étudiant</small> <textarea rows="6" required maxlength="2000" [(ngModel)]="x.texte"></textarea></label>
          }
          @case ('cloture') { <label>Compte rendu <textarea rows="8" required maxlength="4000" [(ngModel)]="x.texte"></textarea></label> }
          @case ('validation') { <label>Commentaire <small>facultatif</small> <textarea rows="4" [(ngModel)]="x.texte"></textarea></label> }
          @case ('rejet') { <label>Points à reprendre <small>visible par l’étudiant</small> <textarea rows="5" required [(ngModel)]="x.texte"></textarea></label> }
          @default {
            <label>Date et heure <input type="datetime-local" required [(ngModel)]="x.date"></label>
            <label>Lieu ou lien <small>facultatif</small> <input maxlength="200" [(ngModel)]="x.lieu"></label>
            <label>Ordre du jour <small>facultatif</small> <textarea rows="3" maxlength="1000" [(ngModel)]="x.ordreDuJour"></textarea></label>
            @if (x.type === 'reunion' && x.cible.statut === 'REALISEE') { <label>Compte rendu <textarea rows="5" maxlength="4000" [(ngModel)]="x.texte"></textarea></label> }
          }
        }
      </app-volet>
    }`
})
export class Enseignant {
  api = inject(Api); moment = moment; estClos = estClos;
  private id = inject(Auth).session()!.id;
  onglets = ['Suivi', 'Réunions', 'Étudiants']; onglet = this.onglets[0];
  etapes: any[] = []; etudiants: any[] = []; stages: any[] = [];
  agenda: { titre: string; reunions: any[] }[] = [];
  titres: Record<string, [string, string]> = {
    observation: ['Ajouter une observation', 'Ajouter'], planification: ['Planifier une réunion', 'Planifier'],
    reunion: ['Modifier la réunion', 'Enregistrer'], cloture: ['Compte rendu de réunion', 'Marquer comme réalisée'],
    validation: ['Valider l’étape', 'Valider'], rejet: ['Demander une reprise', 'Envoyer']
  };
  saisie: any = null;

  ngOnInit() { this.charger(); }
  charger() {
    const base = `/enseignants/${this.id}`;
    this.api.get(`${base}/etapes-en-attente`, r => this.etapes = r);
    this.api.get(`${base}/stages`, r => this.stages = r);
    this.api.get(`${base}/etudiants`, r => this.etudiants = r);
    this.api.get(`${base}/reunions`, r => this.agenda = [
      { titre: 'À venir ou à clôturer', reunions: r.filter(x => x.statut === 'PLANIFIEE').reverse() },
      { titre: 'Historique', reunions: r.filter(x => x.statut !== 'PLANIFIEE') }
    ]);
  }
  stage(id: number) { return this.stages.find(s => s.id === id); }
  estLien(lieu: string) { return /^https?:\/\//.test(lieu); }

  ouvrir(type: string, cible: any) {
    const s = cible.stageId ? this.stage(cible.stageId) : cible;
    this.saisie = {
      type, cible, precision: [cible.titre, s?.etudiantNom].filter(Boolean).join(', '), nature: 'OBSERVATION',
      texte: cible.compteRendu ?? '', date: cible.dateReunion?.slice(0, 16) ?? '', lieu: cible.lieu ?? '', ordreDuJour: cible.ordreDuJour ?? ''
    };
  }
  valider() {
    const x = this.saisie, id = x.cible.id, texte = encodeURIComponent(x.texte);
    const fini = (message: string) => () => { this.saisie = null; this.api.annoncer(message); this.charger(); };
    const reunion = { dateReunion: x.date || null, lieu: x.lieu, ordreDuJour: x.ordreDuJour };
    switch (x.type) {
      case 'observation': return this.api.post(`/stages/${id}/observations`, { contenu: x.texte, type: x.nature }, fini('Observation ajoutée.'));
      case 'planification': return this.api.post(`/stages/${id}/reunions`, reunion, fini('Réunion planifiée.'));
      case 'reunion': return this.api.put(`/reunions/${id}`, fini('Réunion modifiée.'), { ...reunion, compteRendu: x.texte || null });
      case 'cloture': return this.api.patch(`/reunions/${id}/realisee?compteRendu=${texte}`, fini('Compte rendu enregistré.'));
      default: return this.api.patch(`/etapes/${id}/${x.type}?commentaire=${texte}`, fini(x.type === 'rejet' ? 'Demande de reprise envoyée.' : 'Étape validée.'));
    }
  }
  private confirmer(titre: string, r: any, action: string, ok: () => void) {
    this.api.question.set({ titre, texte: `${this.stage(r.stageId)?.etudiantNom}, ${moment(r.dateReunion)}.`, action, ok });
  }
  annuler(r: any) {
    this.confirmer('Annuler cette réunion ?', r, 'Annuler la réunion', () =>
      this.api.patch(`/reunions/${r.id}/annulation`, () => { this.api.annoncer('Réunion annulée.'); this.charger(); }));
  }
  supprimer(r: any) {
    this.confirmer('Supprimer cette réunion ?', r, 'Supprimer', () =>
      this.api.delete(`/reunions/${r.id}`, () => { this.api.annoncer('Réunion supprimée.'); this.charger(); }));
  }
}
