import { DialogRef } from '@angular/cdk/dialog';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatarPicker } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiDialog, UiDialogs } from '@vertyll/ui/dialog';
import { UiField, UiInput } from '@vertyll/ui/field';
import { filter, finalize, switchMap } from 'rxjs';
import { ErrorMessages } from '../core/errors/error-messages';
import { Session } from '../core/session/session';
import { Deletion } from '../shared/deletion';
import { Failure } from '../shared/failure';
import { Refusal } from '../shared/refusal';
import { CropPicture } from './crop-picture';

/** The signed-in person's name, bio and picture; the picture is kept at once, the rest with the form. */
@Component({
  selector: 'app-edit-profile',
  imports: [Failure, ReactiveFormsModule, TranslatePipe, UiAvatarPicker, UiButton, UiDialog, UiField, UiInput],
  templateUrl: './edit-profile.html',
  styleUrl: './edit-profile.css',
})
export class EditProfile {
  private readonly http = inject(HttpClient);
  private readonly session = inject(Session);
  private readonly dialogs = inject(UiDialogs);
  private readonly deletion = inject(Deletion);
  private readonly errors = inject(ErrorMessages);

  protected readonly dialog = inject<DialogRef>(DialogRef);
  protected readonly me = this.session.me;
  protected readonly longestName = 50;
  protected readonly longestBio = 160;
  protected readonly saving = signal(false);
  protected readonly refusal = new Refusal();

  protected readonly form = new FormGroup({
    name: new FormControl(this.me()?.name ?? '', { nonNullable: true }),
    bio: new FormControl(this.me()?.bio ?? '', { nonNullable: true }),
  });

  protected changePicture(file: File): void {
    this.dialogs
      .open<boolean>(CropPicture, { data: file })
      .closed.pipe(
        filter(changed => changed === true),
        switchMap(() => this.session.load()),
      )
      .subscribe();
  }

  protected async removePicture(): Promise<void> {
    const confirmed = await this.deletion.confirm('profile.removeAvatar', 'profile.removeAvatarConfirm');
    if (confirmed) {
      this.http
        .delete('/api/me/avatar')
        .pipe(switchMap(() => this.session.load()))
        .subscribe({ error: (error: unknown) => this.errors.show(error) });
    }
  }

  protected save(): void {
    this.saving.set(true);
    this.refusal.clear();
    this.http
      .patch('/api/me', this.form.getRawValue(), { headers: { 'Content-Type': 'application/merge-patch+json' } })
      .pipe(
        switchMap(() => this.session.load()),
        finalize(() => this.saving.set(false)),
      )
      .subscribe({
        next: () => this.dialog.close(),
        error: (error: unknown) => this.refusal.take(error),
      });
  }
}
