import { AfterViewInit, Component, ElementRef, EventEmitter, Input, Output, ViewChild, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from './api';

const LIBELLES: Record<string, string> = {
  EN_ATTENTE: 'En attente', EN_COURS: 'En cours', TERMINE: 'Terminé', VALIDE: 'Validé', ANNULE: 'Annulé',
  A_FAIRE: 'À faire', SOUMISE: 'Soumise', VALIDEE: 'Validée', REJETEE: 'À reprendre',
  PLANIFIEE: 'Planifiée', REALISEE: 'Réalisée', ANNULEE: 'Annulée', APPROUVEE: 'Approuvée', REFUSEE: 'Refusée',
  OBSERVATION: 'Observation', RECOMMANDATION: 'Recommandation',
  CAHIER_DES_CHARGES: 'Cahier des charges', RAPPORT: 'Rapport', CODE_SOURCE: 'Code source', PRESENTATION: 'Présentation', AUTRE: 'Autre'
};
export const libelle = (code: string) => LIBELLES[code] ?? code;
/** Un stage validé ou annulé n'accepte plus de suivi. */
export const estClos = (statut?: string) => statut === 'VALIDE' || statut === 'ANNULE';

const format = (options: Intl.DateTimeFormatOptions) => {
  const f = new Intl.DateTimeFormat('fr-FR', options);
  // une date seule est lue à minuit heure locale, sinon elle peut reculer d'un jour
  return (d?: string | null) => d ? f.format(new Date(d.length === 10 ? d + 'T00:00' : d)) : 'Non définie';
};
export const jour = format({ day: 'numeric', month: 'short', year: 'numeric' });
export const moment = format({ weekday: 'short', day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit' });

@Component({
  selector: 'app-statut',
  template: `<span class="statut" [class]="valeur">{{ libelle(valeur) }}</span>`
})
export class Statut { @Input() valeur = ''; libelle = libelle; }

/** Panneau latéral de saisie. La balise dialog gère le focus et la touche Échap. */
@Component({
  selector: 'app-volet',
  imports: [FormsModule],
  template: `
    <dialog class="volet" #d aria-labelledby="titre-volet" (cancel)="$event.preventDefault(); fermer.emit()">
      <form ngNativeValidate (ngSubmit)="valider.emit()">
        <header><h2 id="titre-volet">{{ titre }}</h2>@if (precision) { <p>{{ precision }}</p> }</header>
        <div class="corps">
          <ng-content />
          <p class="erreur" role="alert">{{ api.erreur() }}</p>
        </div>
        <footer>
          <button type="button" class="secondaire" (click)="fermer.emit()">Annuler</button>
          <button type="submit" [class.danger]="danger" [disabled]="api.occupe()">{{ action }}</button>
        </footer>
      </form>
    </dialog>`
})
export class Volet implements AfterViewInit {
  @Input() titre = '';
  @Input() precision = '';
  @Input() action = 'Enregistrer';
  @Input() danger = false;
  @Output() valider = new EventEmitter<void>();
  @Output() fermer = new EventEmitter<void>();
  @ViewChild('d') private dialogue!: ElementRef<HTMLDialogElement>;
  api = inject(Api);

  ngOnInit() { this.api.erreur.set(''); }
  ngAfterViewInit() { 
    const d = this.dialogue.nativeElement;
    d.showModal();
    // sinon le navigateur donne le focus à la zone défilante
    d.querySelector<HTMLElement>('.corps :is(input, select, textarea)')?.focus();
  }
  ngOnDestroy() { this.dialogue.nativeElement.close(); }
}
