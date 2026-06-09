import { Component, inject } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-invigilator-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './invigilator-layout.html',
  styleUrl: './invigilator-layout.css'
})
export class InvigilatorLayoutComponent {
  auth = inject(AuthService);
  username    = this.auth.getUsername();
  userInitial = this.username.charAt(0).toUpperCase();
  logout() { this.auth.logout(); }
}
