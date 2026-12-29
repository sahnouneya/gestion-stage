import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Auth } from './auth';
import { Statut, Volet, estClos, jour, libelle } from './commun';
import { Demande } from './demande';

@Component({
  imports: [Demande, FormsModule, Statut, Volet],
  template: `
    @if (stage) {
      <div class="entete"><div><h2>{{ stage.sujet }}</h2><p>{{ stage.entrepriseNom }}</p></div><app-statut [valeur]="stage.statut" /></div>
      <dl class="chiffres faits">
        <div><dt>Période</dt><dd>{{ jour(stage.dateDebut) }} au {{ jour(stage.dateFin) }}</dd></div>
        <div><dt>Encadrant</dt><dd>{{ stage.encadrantNom ?? 'Non affecté' }}</dd></div>
        <div><dt>Tuteur en entreprise</dt><dd>{{ stage.tuteurEntreprise || 'Non renseigné' }}</dd></div>
        <div><dt>Étapes validées</dt><dd>{{ validees }} sur {{ etapes.length }}</dd></div>
      </dl>
      <div class="duo">
        <div>
          <section class="carte"><h3>Étapes du stage</h3>
            <ol class="suite etapes">
            @for (e of etapes; track e.id) {
              <li [class]="e.statut"><i aria-hidden="true">{{ e.ordre }}</i>
                <div><b>{{ e.titre }}</b>
                  @if (e.dateLimite) { <span>À rendre pour le {{ jour(e.dateLimite) }}</span> }
                  @if (e.commentaireValidation) { <span>Encadrant : {{ e.commentaireValidation }}</span> }</div>
                <app-statut [valeur]="e.statut" />
                @if (!clos && e.statut !== 'VALIDEE' && e.statut !== 'SOUMISE') { <button class="lien" [attr.aria-label]="'Soumettre ' + e.titre" (click)="soumettre(e)">Soumettre</button> }</li>
            } @empty { <li class="vide">Les étapes n’ont pas encore été définies.</li> }
            </ol>
          </section>
          <section class="carte"><div class="titre"><h3>Avancement</h3>@if (!clos) { <button class="secondaire" (click)="ouvrir('avancement')">Déclarer un avancement</button> }</div>
            <ul class="suite">
            @for (a of avancements; track a.id) {
              <li><div><b>{{ a.description }}</b><span>{{ jour(a.dateDeclaration) }}{{ titreEtape(a.etapeId) }}</span>
                @if (a.difficultes) { <span>Difficultés : {{ a.difficultes }}</span> }</div>
                <span class="taux"><progress max="100" [value]="a.pourcentage"></progress> {{ a.pourcentage }} %</span></li>
            } @empty { <li class="vide">Aucun avancement déclaré.</li> }
            </ul>
          </section>
        </div>
        <div>
          <section class="carte"><div class="titre"><h3>Livrables</h3>@if (!clos) { <button class="secondaire" (click)="ouvrir('livrable')">Déposer</button> }</div>
            <ul class="suite">
            @for (l of livrables; track l.id) {
              <li><div><a [href]="l.lien" target="_blank" rel="noopener">{{ l.titre }}</a><span>{{ libelle(l.type) }}, {{ jour(l.dateDepot) }}</span></div>
                @if (!clos) { <button class="lien danger" [attr.aria-label]="'Supprimer ' + l.titre" (click)="retirer(l)">Supprimer</button> }</li>
            } @empty { <li class="vide">Aucun livrable déposé.</li> }
            </ul>
          </section>
          <section class="carte"><h3>Retours de l’encadrant</h3>
            <ul class="suite">
            @for (o of observations; track o.id) { <li><div><p>{{ o.contenu }}</p><span>{{ libelle(o.type) }} de {{ o.auteurNom }}, {{ jour(o.dateCreation) }}</span></div></li> }
            @empty { <li class="vide">Aucun retour pour le moment.</li> }
            </ul>
          </section>
        </div>
      </div>
    }
    <app-demande />
    @if (saisie; as x) {
      <app-volet [titre]="x.type === 'avancement' ? 'Déclarer un avancement' : 'Déposer un livrable'" [action]="x.type === 'avancement' ? 'Déclarer' : 'Déposer'"
        (valider)="valider()" (fermer)="saisie = null">
        @if (x.type === 'avancement') {
          <label>Travail effectué <textarea rows="4" required maxlength="2000" [(ngModel)]="x.description"></textarea></label>
          <label>Avancement en % <input type="number" min="0" max="100" required [(ngModel)]="x.pourcentage"></label>
          <label>Difficultés rencontrées <small>facultatif</small> <textarea rows="2" maxlength="1000" [(ngModel)]="x.difficultes"></textarea></label>
        } @else {
          <label>Titre <input required maxlength="150" [(ngModel)]="x.titre"></label>
          <label>Lien vers le document <input type="url" required maxlength="500" placeholder="https://" [(ngModel)]="x.lien"></label>
          <label>Type <select [(ngModel)]="x.nature">@for (t of types; track t) { <option [value]="t">{{ libelle(t) }}</option> }</select></label>
        }
        <label>Étape concernée <small>facultatif</small> <select [(ngModel)]="x.etapeId"><option [ngValue]="null">Aucune en particulier</option>
          @for (e of etapes; track e.id) { <option [ngValue]="e.id">{{ e.titre }}</option> }</select></label>
      </app-volet>
    }`
})
export class Etudiant {
  private api = inject(Api);
  private id = inject(Auth).session()!.id;
  jour = jour; libelle = libelle;
  types = ['RAPPORT', 'CAHIER_DES_CHARGES', 'CODE_SOURCE', 'PRESENTATION', 'AUTRE'];
  etapes: any[] = []; avancements: any[] = []; livrables: any[] = []; observations: any[] = [];
  stage: any; saisie: any = null;

  get clos() { return estClos(this.stage?.statut); }
  get validees() { return this.etapes.filter(e => e.statut === 'VALIDEE').length; }
  titreEtape(id?: number) { const e = this.etapes.find(x => x.id === id); return e ? `, ${e.titre}` : ''; }

  ngOnInit() { this.charger(); }
  charger() {
    this.api.get<any>(`/etudiants/${this.id}/stage`, s => {
      this.stage = s;
      this.api.get(`/stages/${s.id}/etapes`, r => this.etapes = r);
      this.api.get(`/stages/${s.id}/avancements`, r => this.avancements = r);
      this.api.get(`/stages/${s.id}/livrables`, r => this.livrables = r);
      this.api.get(`/stages/${s.id}/observations`, r => this.observations = r);
    });
  }
  private fini = (message: string) => () => { this.saisie = null; this.api.annoncer(message); this.charger(); };
  ouvrir(type: string) { this.saisie = { type, etapeId: null, nature: 'RAPPORT' }; }
  valider() {
    const { type, description, pourcentage, difficultes, titre, lien, nature, etapeId } = this.saisie;
    const base = `/stages/${this.stage.id}`;
    if (type === 'avancement') this.api.post(`${base}/avancements`, { description, pourcentage, difficultes, etapeId }, this.fini('Avancement déclaré.'));
    else this.api.post(`${base}/livrables`, { titre, lien, type: nature, etapeId }, this.fini('Livrable déposé.'));
  }
  retirer(l: any) {
    this.api.question.set({
      titre: 'Supprimer ce livrable ?', texte: `${l.titre} ne sera plus visible par votre encadrant.`, action: 'Supprimer',
      ok: () => this.api.delete(`/livrables/${l.id}`, this.fini('Livrable supprimé.'))
    });
  }
  soumettre(e: any) { this.api.patch(`/etapes/${e.id}/soumission`, this.fini('Étape soumise à votre encadrant.')); }
}
