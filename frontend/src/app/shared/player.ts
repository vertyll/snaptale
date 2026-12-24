import { afterRenderEffect, Component, ElementRef, inject, input, signal, viewChild } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroSpeakerWave, heroSpeakerXMark } from '@ng-icons/heroicons/outline';
import { heroPlaySolid } from '@ng-icons/heroicons/solid';
import { TranslatePipe } from '@ngx-translate/core';
import { mediaQuery } from '@vertyll/ui/utilities';
import { Sound } from './sound';

/**
 * A video that plays while it is the one looked at. A press stops it and starts it again, and the line at its foot says
 * how far it is and goes to another place in it. For one who asked for less motion it waits for the press.
 */
@Component({
  selector: 'app-player',
  imports: [NgIcon, TranslatePipe],
  viewProviders: [provideIcons({ heroPlaySolid, heroSpeakerWave, heroSpeakerXMark })],
  templateUrl: './player.html',
  styleUrl: './player.css',
})
export class Player {
  private readonly video = viewChild.required<ElementRef<HTMLVideoElement>>('video');
  private readonly still = mediaQuery('(prefers-reduced-motion: reduce)');

  /** The address of the video. */
  readonly src = input.required<string>();

  /** Whether it is the one looked at; another waits, loaded ahead. */
  readonly active = input(true);

  protected readonly sound = inject(Sound);

  /** Stopped by the person, or not started, which a sign over the video says. */
  protected readonly stopped = signal(false);

  /** How far it is, from 0 to 1. */
  protected readonly position = signal(0);

  constructor() {
    // After the render, as the browser starts a video by itself only once it knows it is muted.
    afterRenderEffect(() => this.handleActive(this.active(), this.video().nativeElement));
  }

  toggle(): void {
    const video = this.video().nativeElement;
    if (video.paused) {
      this.play(video);
    } else {
      video.pause();
      this.stopped.set(true);
    }
  }

  /** An upright video may fill its place; a wide one would lose too much of itself. */
  protected readonly upright = signal(false);

  protected follow({ currentTime, duration }: HTMLVideoElement): void {
    this.position.set(duration ? currentTime / duration : 0);
  }

  protected seek(position: string): void {
    const video = this.video().nativeElement;
    if (video.duration) {
      video.currentTime = Number(position) * video.duration;
      this.follow(video);
    }
  }

  private handleActive(active: boolean, video: HTMLVideoElement): void {
    if (!active) {
      video.pause();
      video.currentTime = 0;
    } else if (this.still()) {
      this.stopped.set(true);
    } else {
      this.play(video);
    }
  }

  private play(video: HTMLVideoElement): void {
    this.stopped.set(false);
    // The browser refuses a video with sound before the first press, or stops one that has just been left.
    video.play().catch(() => this.stopped.set(video.paused && this.active()));
  }
}
