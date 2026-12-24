import { computed, effect, inject, Injectable, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterStateSnapshot, TitleStrategy } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';

const APPLICATION = 'SnapTale';

/** Names the open page in the browser's tab: by the key its route gives, or by what the page itself shows. */
@Injectable({ providedIn: 'root' })
export class PageTitle extends TitleStrategy {
  private readonly document = inject(Title);
  private readonly translate = inject(TranslateService);
  private readonly key = signal('');
  private readonly shown = signal('');

  private readonly title = computed<string>(() => {
    const page = this.shown() || (this.key() && this.translate.instant(this.key()));
    return page ? `${page} | ${APPLICATION}` : APPLICATION;
  });

  constructor() {
    super();
    effect(() => this.document.setTitle(this.title()));
  }

  override updateTitle(snapshot: RouterStateSnapshot): void {
    this.shown.set('');
    this.key.set(this.buildTitle(snapshot) ?? '');
  }

  /** Names the page after what it shows, such as a person, until another page opens. */
  show(name: string): void {
    this.shown.set(name);
  }
}
