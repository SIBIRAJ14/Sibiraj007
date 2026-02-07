import { Routes } from '@angular/router';

import { Login } from './auth/login/login';
import { SidebarComponent } from './layout/sidebar.component/sidebar.component';

import { Dashboard } from './layout/dashboard/dashboard';
import { Customers } from './layout/customers/customers';
import { Addcustomers } from './layout/addcustomers/addcustomers';
import { Updatecustomers } from './layout/updatecustomers/updatecustomers';
import { Fetchcustomers } from './layout/fetchcustomers/fetchcustomers';

import { Creditcards } from './layout/creditcards/creditcards';
import { Addcards } from './layout/addcards/addcards';
import { Updatecards } from './layout/updatecards/updatecards';
import { Fetchcards } from './layout/fetchcards/fetchcards';

import { About } from './layout/about/about';

import { authGuard } from './auth/auth-guard';

export const routes: Routes = [

  /* 🔓 PUBLIC ROUTE */
  { path: 'login', component: Login },

  /* 🔒 PROTECTED LAYOUT */
  {
    path: '',
    canActivate: [authGuard],
    children: [

      { path: 'dashboard', component: Dashboard },

      /* 👥 CUSTOMER ROUTES */
      { path: 'customers', component: Customers },
      { path: 'customers/add', component: Addcustomers },
      { path: 'customers/update/:id', component: Updatecustomers},
      { path: 'customers/fetch', component: Fetchcustomers },

      /* 💳 CREDIT CARD ROUTES */
      { path: 'creditcards', component: Creditcards },
      { path: 'creditcards/add', component: Addcards },
      { path: 'creditcards/update/:id', component: Updatecards },
      { path: 'creditcards/fetch', component: Fetchcards },

      /* ℹ️ ABOUT */
      { path: 'about', component: About },

      /* DEFAULT */
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  /* ❌ FALLBACK */
  { path: '**', redirectTo: 'login' }
];
