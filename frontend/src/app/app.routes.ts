import { Routes } from '@angular/router';
import { administratorGuard } from './core/session/administrator-guard';
import { sessionGuard } from './core/session/session-guard';
import { Layout } from './layout/layout';

export const routes: Routes = [
  {
    path: 'post/:id',
    loadComponent: () => import('./post/post-page').then(m => m.PostPage),
  },
  {
    path: '',
    component: Layout,
    children: [
      {
        path: '',
        pathMatch: 'full',
        data: { full: true },
        loadComponent: () => import('./feed/feed-page').then(m => m.FeedPage),
      },
      {
        path: 'following',
        title: 'nav.followed',
        data: { full: true, followed: true },
        canActivate: [sessionGuard],
        loadComponent: () => import('./feed/feed-page').then(m => m.FeedPage),
      },
      {
        path: 'search',
        title: 'nav.search',
        loadComponent: () => import('./search/search-page').then(m => m.SearchPage),
      },
      {
        path: 'profile/:id',
        loadComponent: () => import('./profile/profile-page').then(m => m.ProfilePage),
      },
      {
        path: 'upload',
        title: 'upload.title',
        canActivate: [sessionGuard],
        loadComponent: () => import('./upload/upload-page').then(m => m.UploadPage),
      },
      {
        path: 'translations',
        title: 'translations.title',
        canActivate: [administratorGuard],
        loadComponent: () => import('./translations/translations-page').then(m => m.TranslationsPage),
      },
      {
        path: 'forbidden',
        title: 'error.forbidden',
        loadComponent: () => import('./shared/forbidden').then(m => m.Forbidden),
      },
      {
        path: 'terms',
        title: 'legal.terms.title',
        data: { document: 'terms' },
        loadComponent: () => import('./legal/legal-page').then(m => m.LegalPage),
      },
      {
        path: 'privacy',
        title: 'legal.privacy.title',
        data: { document: 'privacy' },
        loadComponent: () => import('./legal/legal-page').then(m => m.LegalPage),
      },
      {
        path: '**',
        title: 'error.notFound',
        loadComponent: () => import('./shared/not-found').then(m => m.NotFound),
      },
    ],
  },
];
