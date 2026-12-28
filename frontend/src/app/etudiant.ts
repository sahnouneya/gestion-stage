import { Component, inject } from '@angular/core';
import { Api } from './api';
import { Auth } from './auth';
import { Demande } from './demande';

@Component({
  imports: [Demande],
  template: `
    <app-demande />
    @if (stage) {
      <section class="carte"><h2>{{ stage.sujet }}</h2>
      <p>{{ stage.entrepriseNom }}, du {{ stage.dateDebut }} au {{ stage.dateFin }}, encadrant : {{ stage.encadrantNom }} ({{ stage.statut }})</p>

      </section>
      <section class="carte"><h3>Étapes</h3>
      @for (e of etapes; track e.id) {
        <p>{{ e.ordre }}. {{ e.titre }} : {{ e.statut }}
          @if (e.statut !== 'VALIDEE' && e.statut !== 'SOUMISE') { <button (click)="soumettre(e.id)">Soumettre</button> }</p>
      }
      </section>
      <section class="carte"><h3>Déclarer l’avancement</h3>
      <input placeholder="Description" #d> <input type="number" min="0" max="100" placeholder="%" #p>
      <button (click)="declarer(d.value, p.value)">Déclarer</button>
      @for (a of avancements; track a.id) { <p><progress max="100" [value]="a.pourcentage"></progress> {{ a.pourcentage }} % : {{ a.description }}</p> }
      </section>
      <section class="carte"><h3>Livrables</h3>
      @for (l of livrables; track l.id) { <p><a [href]="l.lien" target="_blank">{{ l.titre }}</a> <button class="danger" (click)="retirer(l.id)">Supprimer</button></p> }
      <input placeholder="Titre" #t> <input placeholder="https://…" #u>
      <button (click)="deposer(t.value, u.value)">Déposer</button>
      </section>
      <section class="carte"><h3>Observations</h3>
      @for (o of observations; track o.id) { <p><span class="badge">{{ o.type }}</span> {{ o.auteurNom }} : {{ o.contenu }}</p> }
      </section>
    }`
})
export class Etudiant {
  private api = inject(Api);
  private id = inject(Auth).session()!.id;
  etapes: any[] = []; avancements: any[] = []; livrables: any[] = []; observations: any[] = [];
  stage: any;

  ngOnInit() { this.charger(); }
  charger() {
    this.stage = null;
    this.api.get<any>(`/etudiants/${this.id}/stage`, s => {
      this.stage = s;
      this.api.get(`/stages/${s.id}/etapes`, r => this.etapes = r);
      this.api.get(`/stages/${s.id}/avancements`, r => this.avancements = r);
      this.api.get(`/stages/${s.id}/livrables`, r => this.livrables = r);
      this.api.get(`/stages/${s.id}/observations`, r => this.observations = r);
    });
  }
  retirer(id: number) { this.api.delete(`/livrables/${id}`, () => this.charger()); }
  soumettre(etape: number) {
    this.api.patch(`/etapes/${etape}/soumission`, () => this.charger());
  }
  declarer(description: string, pourcentage: string) {
    this.api.post(`/stages/${this.stage.id}/avancements`,
      { description, pourcentage: pourcentage === '' ? null : Number(pourcentage) }, () => this.charger());
  }
  deposer(titre: string, lien: string) {
    this.api.post(`/stages/${this.stage.id}/livrables`, { titre, lien }, () => this.charger());
  }
}
