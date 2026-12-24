import { bootstrapApplication } from '@angular/platform-browser';
import { App } from './app/app';
import { appConfig } from './app/app.config';

// Every text comes from the back end, so without it there is nothing to show but what `index.html` holds.
bootstrapApplication(App, appConfig).catch((error: unknown) => {
  console.error(error);
  document.getElementById('unavailable')?.removeAttribute('hidden');
});
