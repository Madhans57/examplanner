import { Component, inject } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-student-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './student-layout.html',
  styleUrl: './student-layout.css'
})
export class StudentLayoutComponent {
  auth = inject(AuthService);
  username    = this.auth.getUsername();
  userInitial = this.username.charAt(0).toUpperCase();
  logout() { this.auth.logout(); }
}
