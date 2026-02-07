import { Component } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { SidebarComponent } from './layout/sidebar.component/sidebar.component';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, SidebarComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {

  showSidebar = false;

  constructor(private router: Router) {

    // ✅ FIX 1: set immediately on app load
    this.showSidebar = !this.router.url.startsWith('/login');

    // ✅ FIX 2: update on route change
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.showSidebar = !event.urlAfterRedirects.startsWith('/login');
      }
    });
  }
}