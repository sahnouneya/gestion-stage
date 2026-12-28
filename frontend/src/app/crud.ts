import { Component, Input, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';

export interface Champ { cle: string; libelle: string; options?: string[]; }

@Component({
  selector: 'app-crud',
  imports: [FormsModule],
  template: `
    <section class="carte">
      <h2>{{ titre }}</h2>
      <div class="grille">
        @for (c of champs; track c.cle) {
          <label>{{ c.libelle }}
            @if (c.options) {
              <select [(ngModel)]="form[c.cle]">
                @for (o of c.options; track o) { <option [value]="o">{{ o }}</option> }
              </select>
            } @else { <input [(ngModel)]="form[c.cle]"> }
          </label>
        }
      </div>
      <button (click)="enregistrer()">{{ id ? 'Enregistrer' : 'Ajouter' }}</button>
      @if (id) { <button class="secondaire" (click)="vider()">Annuler</button> }
    </section>
    <section class="carte">
      <input placeholder="Rechercher" #q (input)="charger(q.value)">
      <table>
        <tr>@for (c of champs; track c.cle) { <th>{{ c.libelle }}</th> }<th>Actions</th></tr>
        @for (e of lignes; track e.id) {
          <tr>
            @for (c of champs; track c.cle) { <td>{{ e[c.cle] }}</td> }
            <td class="actions">
              <button class="secondaire" (click)="modifier(e)">Modifier</button>
              <button class="danger" (click)="supprimer(e.id)">Supprimer</button>
              @if (role) {
                <input type="password" placeholder="Mot de passe (8 min.)" autocomplete="new-password" #m>
                <button class="secondaire" (click)="motDePasse(e.id, m.value); m.value = ''">Définir</button>
              }
            </td>
          </tr>
        }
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
