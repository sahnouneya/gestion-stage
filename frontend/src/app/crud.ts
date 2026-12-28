import { Component, Input, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';

export interface Champ { cle: string; libelle: string; exemple?: string; options?: string[]; }

@Component({
  selector: 'app-crud',
  imports: [FormsModule],
  template: `
    <section class="carte">
      <div class="titre"><h2>{{ titre }}</h2><span>{{ id ? 'Modification en cours' : 'Nouvel enregistrement' }}</span></div>
      <div class="formulaire">
        @for (c of champs; track c.cle) {
          <label>{{ c.libelle }}
            @if (c.options) {
              <select [ngModel]="form[c.cle] ?? ''" (ngModelChange)="form[c.cle] = $event">
                <option value="">Choisir…</option>
                @for (o of c.options; track o) { <option [value]="o">{{ o }}</option> }
              </select>
            } @else { <input [placeholder]="c.exemple ?? ''" [(ngModel)]="form[c.cle]"> }
          </label>
        }
        <div class="valider">
          @if (id) { <button class="secondaire" (click)="vider()">Annuler</button> }
          <button (click)="enregistrer()">{{ id ? 'Enregistrer' : 'Ajouter' }}</button>
        </div>
      </div>
    </section>
    <section class="carte liste gestion">
      <div class="titre">
        <h2>Liste des {{ titre.toLowerCase() }} <span class="puce">{{ nombre }}</span></h2>
        <label class="recherche"><svg class="ico"><use href="icones.svg#loupe" /></svg>
          <input type="search" placeholder="Rechercher…" aria-label="Rechercher" #q (input)="charger(q.value)"></label>
      </div>
      <table>
        <thead><tr>@for (c of champs; track c.cle) { <th>{{ c.libelle }}</th> }<th>Actions</th></tr></thead>
        <tbody>
        @for (e of lignes; track e.id) {
          <tr>
            @for (c of champs; track c.cle) { <td [class.code]="c.cle === 'matricule'">{{ e[c.cle] || '—' }}</td> }
            <td class="actions">
              <button class="secondaire" (click)="modifier(e)">Modifier</button>
              <button class="danger" (click)="supprimer(e.id)">Supprimer</button>
              @if (role) {
                <input type="password" placeholder="Mot de passe (8 min.)" aria-label="Nouveau mot de passe" autocomplete="new-password" #m>
                <button class="secondaire" (click)="motDePasse(e.id, m.value); m.value = ''">Définir</button>
              }
            </td>
          </tr>
        } @empty { <tr><td class="vide" [attr.colspan]="champs.length + 1">Aucun résultat.</td></tr> }
        </tbody>
      </table>
      <p class="succes">{{ message }}</p>
    </section>`
})
export class Crud {
  @Input() titre = '';
  @Input() url = '';
  @Input() champs: Champ[] = [];
  @Input() role = '';
  private api = inject(Api);
  lignes: any[] = []; form: Record<string, string> = {}; id: number | null = null; message = '';

  /** « 4 étudiants », « 1 étudiant » : premier mot du titre, accordé. */
  get nombre() {
    const mot = this.titre.split(' ')[0].toLowerCase(), n = this.lignes.length;
    return `${n} ${n > 1 ? mot : mot.replace(/s$/, '')}`;
  }
  ngOnInit() { this.charger(); }
  charger(q = '') { this.api.get(`${this.url}?q=${encodeURIComponent(q)}`, r => this.lignes = r); }
  vider() { this.form = {}; this.id = null; }
  modifier(e: any) {
    this.id = e.id;
    this.form = Object.fromEntries(this.champs.map(c => [c.cle, e[c.cle] ?? '']));
  }
  enregistrer() {
    const fini = () => { this.vider(); this.charger(); };
    if (this.id) this.api.put(`${this.url}/${this.id}`, fini, this.form);
    else this.api.post(this.url, this.form, fini);
  }
  supprimer(id: number) {
    if (confirm('Supprimer définitivement cet élément ?')) this.api.delete(`${this.url}/${id}`, () => this.charger());
  }
  motDePasse(id: number, motDePasse: string) {
    this.message = '';
    this.api.put(`/comptes/${this.role}/${id}`, () => this.message = 'Mot de passe enregistré.', { motDePasse });
  }
}
