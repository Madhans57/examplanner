import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../../core/api.service';
import { UserResponse, CreateUserRequest, Role } from '../../../core/models';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './users.html',
  styleUrl: './users.css'
})
export class UsersComponent implements OnInit {
  private api = inject(ApiService);

  users      = signal<UserResponse[]>([]);
  loading    = signal(false);
  error      = signal('');
  success    = signal('');
  showModal      = signal(false);
  showRoleModal  = signal(false);
  submitting     = signal(false);

  newUser: CreateUserRequest = { username: '', password: '', fullName: '', email: '', role: 'ROLE_STUDENT' };
  selectedUser: UserResponse | null = null;
  newRole: Role = 'ROLE_STUDENT';
  roles: Role[] = ['ROLE_STUDENT', 'ROLE_INVIGILATOR'];

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.api.getUsers().subscribe({
      next: res => { this.users.set(res.data); this.loading.set(false); },
      error: err => { this.error.set(err?.error?.message || 'Failed to load users.'); this.loading.set(false); }
    });
  }

  openCreate() {
    this.error.set('');
    this.success.set('');
    this.newUser = { username: '', password: '', fullName: '', email: '', role: 'ROLE_STUDENT', referenceCode: '', department: '' };
    this.showModal.set(true);
  }

  createUser() {
    this.error.set('');
    if (!this.newUser.username?.trim())      { this.error.set('Username is required.'); return; }
    if (!this.newUser.fullName?.trim())      { this.error.set('Full name is required.'); return; }
    if (!this.newUser.email?.trim())         { this.error.set('Email is required.'); return; }
    if (!this.newUser.password)              { this.error.set('Password is required.'); return; }
    if (this.newUser.password.length < 8)   { this.error.set('Password must be at least 8 characters.'); return; }
    if (!this.newUser.referenceCode?.trim()) { this.error.set('Reference code is required (Student Code or Employee Code).'); return; }

    this.submitting.set(true);
    this.api.createUser(this.newUser).subscribe({
      next: () => {
        this.success.set('User created successfully!');
        this.showModal.set(false);
        this.submitting.set(false);
        this.load();
        setTimeout(() => this.success.set(''), 4000);
      },
      error: err => {
        this.error.set(err?.error?.message || 'Failed to create user.');
        this.submitting.set(false);
      }
    });
  }

  openRole(user: UserResponse) {
    this.error.set('');
    this.success.set('');
    this.selectedUser = user;
    this.newRole = user.role;
    this.showRoleModal.set(true);
  }

  updateRole() {
    if (!this.selectedUser) return;
    this.submitting.set(true);
    this.api.updateRole(this.selectedUser.id, { role: this.newRole }).subscribe({
      next: () => {
        this.success.set('Role updated successfully!');
        this.showRoleModal.set(false);
        this.submitting.set(false);
        this.load();
        setTimeout(() => this.success.set(''), 4000);
      },
      error: err => { this.error.set(err?.error?.message || 'Failed to update role.'); this.submitting.set(false); }
    });
  }

  deleteUser(user: UserResponse) {
    if (!confirm(`Delete user "${user.username}"? This cannot be undone.`)) return;
    this.api.deleteUser(user.id).subscribe({
      next: () => { this.success.set('User deleted.'); this.load(); setTimeout(() => this.success.set(''), 4000); },
      error: err => this.error.set(err?.error?.message || 'Failed to delete user.')
    });
  }

  roleBadge(role: Role) {
    return role === 'ROLE_ADMIN' ? 'badge-blue' : role === 'ROLE_STUDENT' ? 'badge-teal' : 'badge-orange';
  }

  roleLabel(role: Role) {
    return role === 'ROLE_ADMIN' ? 'Admin' : role === 'ROLE_STUDENT' ? 'Student' : 'Invigilator';
  }
}
