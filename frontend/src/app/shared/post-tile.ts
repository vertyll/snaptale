import { Component, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroChatBubbleOvalLeft, heroHeart } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiInView } from '@vertyll/ui/directives';
import { UiCompactPipe } from '@vertyll/ui/pipes';
import { Post } from './posts';

/** A video among others. It is loaded as it comes into view, and plays while the pointer is on it. */
@Component({
  selector: 'app-post-tile',
  imports: [NgIcon, RouterLink, TranslatePipe, UiAvatar, UiCompactPipe, UiInView],
  viewProviders: [provideIcons({ heroChatBubbleOvalLeft, heroHeart })],
  templateUrl: './post-tile.html',
  styleUrl: './post-tile.css',
})
export class PostTile {
  readonly post = input.required<Post>();

  /** Whether its text and its author stand under it. */
  readonly captioned = input(false);

  protected readonly seen = signal(false);

  protected play(video: HTMLVideoElement): void {
    // It fails when the pointer leaves before the video has started, which is no error.
    video.play().catch(() => undefined);
  }
}
