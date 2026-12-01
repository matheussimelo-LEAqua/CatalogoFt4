import { Component } from '@angular/core';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'ft4-footer',
  standalone: true,
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.scss',
})
export class FooterComponent {
  readonly anoAtual = new Date().getFullYear();
  readonly emailComercial = environment.emailComercial;
  readonly whatsappDisplay = environment.whatsappDisplay;
  readonly whatsappUrl = `https://wa.me/${environment.whatsappFt4}`;
}
