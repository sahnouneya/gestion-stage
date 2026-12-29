import { Component, Input, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';
import { Volet } from './commun';

export interface Champ { cle: string; libelle: string; exemple?: string; options?: string[]; requis?: boolean; }

@Component({
  selector: 'app-crud',
  imports: [FormsModule, Volet],
  template: `
    <div class="entete">
      <div><h2>{{ titre }}</h2><p>{{ nombre }}</p></div>
      <label class="recherche"><svg class="ico" aria-hidden="true"><use href="icones.svg#loupe" /></svg>
        <input type="search" placeholder="Rechercher" [attr.aria-label]="'Rechercher : ' + titre" #q (input)="charger(q.value)"></label>
      <button (click)="ouvrir()">{{ ajout }}</button>
    </div>
    <section class="carte tableau">
      <table>
        <thead><tr>@for (c of champs; track c.cle) { <th>{{ c.libelle }}</th> }<th class="fin"><span class="invisible">Actions</span></th></tr></thead>
        <tbody>
        @for (e of lignes; track e.id) {
          <tr>
            @for (c of champs; track c.cle) { <td [class.vide]="!e[c.cle]">{{ e[c.cle] || '–' }}</td> }
            <td class="fin">
              <button class="lien" [attr.aria-label]="'Modifier ' + nom(e)" (click)="ouvrir(e)">Modifier</button>
              <button class="lien danger" [attr.aria-label]="'Supprimer ' + nom(e)" (click)="supprimer(e)">Supprimer</button>
            </td>
          </tr>
        } @empty { <tr><td class="vide" [attr.colspan]="champs.length + 1">{{ q.value ? 'Aucun résultat pour cette recherche.' : 'Aucun enregistrement.' }}</td></tr> }
        </tbody>
      </table>
    </section>
    @if (ouvert) {
      <app-volet [titre]="id ? 'Modifier la fiche' : ajout" [precision]="id ? nom(form) : ''" [action]="id ? 'Enregistrer' : 'Ajouter'"
        (valider)="enregistrer()" (fermer)="ouvert = false">
        @for (c of champs; track c.cle) {
          <label>{{ c.libelle }} @if (!c.requis) { <small>facultatif</small> }
            @if (c.options) {
              <select [ngModel]="form[c.cle] ?? ''" (ngModelChange)="form[c.cle] = $event">
                <option value="">Choisir</option>
                @for (o of c.options; track o) { <option [value]="o">{{ o }}</option> }
              </select>
            } @else { <input [type]="c.cle === 'email' ? 'email' : 'text'" [placeholder]="c.exemple ?? ''" [required]="!!c.requis" [(ngModel)]="form[c.cle]"> }
          </label>
        }
        @if (id && role) {
          <fieldset><legend>Accès au compte</legend>
            <label for="nouveau-mdp">Nouveau mot de passe <small>8 caractères minimum</small></label>
            <div class="jumeaux"><input id="nouveau-mdp" type="password" autocomplete="new-password" #m>
              <button type="button" class="secondaire" (click)="motDePasse(m)">Définir</button></div>
          </fieldset>
        }
      </app-volet>
    }`
})
export class Crud {
  @Input() titre = '';
  @Input() ajout = 'Ajouter';
  @Input() url = '';
  @Input() champs: Champ[] = [];
  @Input() role = '';
  private api = inject(Api);
  lignes: any[] = []; form: Record<string, string> = {}; id: number | null = null; ouvert = false;

  /** « 4 étudiants », « 1 étudiant » : premier mot du titre, accordé. */
  get nombre() {
    const mot = this.titre.split(' ')[0].toLowerCase(), n = this.lignes.length;
    return `${n} ${n > 1 ? mot : mot.replace(/s$/, '')}`;
  }
  nom(e: any) { return e.raisonSociale ?? [e.prenom, e.nom].filter(Boolean).join(' '); }
  ngOnInit() { this.charger(); }
  charger(q = '') { this.api.get(`${this.url}?q=${encodeURIComponent(q)}`, r => this.lignes = r); }
  ouvrir(e?: any) {
    this.id = e?.id ?? null;
    this.form = e ? Object.fromEntries(this.champs.map(c => [c.cle, e[c.cle] ?? ''])) : {};
    this.ouvert = true;
  }
  enregistrer() {
    const fini = () => { this.ouvert = false; this.api.annoncer('Fiche enregistrée.'); this.charger(); };
    if (this.id) this.api.put(`${this.url}/${this.id}`, fini, this.form);
    else this.api.post(this.url, this.form, fini);
  }
  supprimer(e: any) {
    this.api.question.set({
      titre: 'Supprimer cette fiche ?', texte: `${this.nom(e)} sera supprimé définitivement.`, action: 'Supprimer',
      ok: () => this.api.delete(`${this.url}/${e.id}`, () => { this.api.annoncer('Fiche supprimée.'); this.charger(); })
    });
  }
  motDePasse(champ: HTMLInputElement) {
    if (champ.value.length < 8) { this.api.erreur.set('Le mot de passe doit compter au moins 8 caractères.'); return; }
    this.api.put(`/comptes/${this.role}/${this.id}`, () => { champ.value = ''; this.ouvert = false; this.api.annoncer('Mot de passe enregistré.'); },
      { motDePasse: champ.value });
  }
}
