import { HttpEventType } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroArrowPath } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiCard } from '@vertyll/ui/card';
import { UiField, UiInput } from '@vertyll/ui/field';
import { UiFile } from '@vertyll/ui/file';
import { UiFileDrop } from '@vertyll/ui/file-drop';
import { UiFormActions } from '@vertyll/ui/form-layout';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiBytesPipe } from '@vertyll/ui/pipes';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { finalize } from 'rxjs';
import { fieldMessagesOf, Message } from '../core/errors/api-error';
import { ErrorMessages } from '../core/errors/error-messages';
import { Session } from '../core/session/session';
import { Failure } from '../shared/failure';
import { Posts } from '../shared/posts';

const MOST_MEGABYTES = 100;
const BYTES_IN_MEGABYTE = 1024 * 1024;

/** A new video: chosen or dropped, looked at, given a caption and published. */
@Component({
  selector: 'app-upload-page',
  imports: [
    Failure,
    NgIcon,
    UiTooltip,
    ReactiveFormsModule,
    TranslatePipe,
    UiButton,
    UiCard,
    UiBytesPipe,
    UiField,
    UiFile,
    UiFileDrop,
    UiFormActions,
    UiInput,
    UiPageHeader,
  ],
  viewProviders: [provideIcons({ heroArrowPath })],
  templateUrl: './upload-page.html',
  styleUrl: './upload-page.css',
})
export class UploadPage {
  private readonly posts = inject(Posts);
  private readonly errors = inject(ErrorMessages);
  private readonly session = inject(Session);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly most = MOST_MEGABYTES;
  protected readonly longest = 300;
  protected readonly file = signal<File | null>(null);
  protected readonly address = signal<string | null>(null);
  protected readonly fileError = signal<Message | undefined>(undefined);
  protected readonly textError = signal<Message | undefined>(undefined);

  /** How much of the video has gone, from 0 to 100, while it is sent. */
  protected readonly progress = signal<number | undefined>(undefined);

  protected readonly form = new FormGroup({
    text: new FormControl('', { nonNullable: true }),
  });

  constructor() {
    this.destroyRef.onDestroy(() => this.forgetFile());
  }

  protected take([file]: readonly File[]): void {
    if (!file) {
      return;
    }
    if (file.type !== 'video/mp4') {
      this.fileError.set({ code: 'upload.onlyMp4' });
    } else if (file.size > MOST_MEGABYTES * BYTES_IN_MEGABYTE) {
      this.fileError.set({ code: 'upload.tooLarge', args: { max: MOST_MEGABYTES } });
    } else {
      this.forgetFile();
      this.file.set(file);
      this.address.set(URL.createObjectURL(file));
    }
  }

  protected clear(): void {
    this.forgetFile();
    this.form.reset();
    this.textError.set(undefined);
  }

  protected forgetFile(): void {
    const address = this.address();
    if (address) {
      URL.revokeObjectURL(address);
    }
    this.address.set(null);
    this.file.set(null);
    this.fileError.set(undefined);
  }

  protected publish(): void {
    const file = this.file();
    if (!file) {
      this.fileError.set({ code: 'errors.media.videoRequired' });
    }
    const text = this.form.controls.text.value;
    this.textError.set(text.trim() ? undefined : { code: 'validation.required' });
    if (!file || !text.trim() || this.progress() !== undefined) {
      return;
    }
    this.progress.set(0);
    this.posts
      .publish(file, text)
      .pipe(
        // Leaving the page stops the sending.
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.progress.set(undefined)),
      )
      .subscribe({
        next: event => {
          if (event.type === HttpEventType.UploadProgress && event.total) {
            this.progress.set(Math.round((event.loaded / event.total) * 100));
          } else if (event.type === HttpEventType.Response) {
            void this.router.navigate(['/profile', this.session.me()?.id]);
          }
        },
        error: (error: unknown) => this.refuse(error),
      });
  }

  private refuse(error: unknown): void {
    const { text, video } = fieldMessagesOf(error);
    this.textError.set(text);
    this.fileError.set(video);
    if (!text && !video) {
      this.errors.show(error);
    }
  }
}
