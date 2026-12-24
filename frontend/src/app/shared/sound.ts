import { Injectable, signal } from '@angular/core';

/** Whether the videos play without sound, as they do until the person turns it on: browsers start only silent ones. */
@Injectable({ providedIn: 'root' })
export class Sound {
  private readonly state = signal(true);

  readonly muted = this.state.asReadonly();

  toggle(): void {
    this.state.update(muted => !muted);
  }
}
