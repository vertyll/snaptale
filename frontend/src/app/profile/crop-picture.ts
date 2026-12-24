import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiDialog } from '@vertyll/ui/dialog';
import { UiImageCrop } from '@vertyll/ui/image-crop';
import { firstValueFrom } from 'rxjs';
import { fieldMessagesOf, Message, messageOf } from '../core/errors/api-error';
import { Failure } from '../shared/failure';

/** How wide and high the picture sent is, in pixels: as large as the back end keeps it. */
const PICTURE_SIZE = 512;

/** Cuts the chosen file to a circle and sends it as the signed-in person's picture; closes with `true` when it is. */
@Component({
  selector: 'app-crop-picture',
  imports: [Failure, TranslatePipe, UiButton, UiDialog, UiImageCrop],
  templateUrl: './crop-picture.html',
  styleUrl: './crop-picture.css',
})
export class CropPicture {
  private readonly http = inject(HttpClient);

  protected readonly dialog = inject<DialogRef<boolean>>(DialogRef);
  protected readonly file = inject<File>(DIALOG_DATA);
  protected readonly saving = signal(false);
  protected readonly failure = signal<Message | undefined>(undefined);

  protected async save(crop: UiImageCrop): Promise<void> {
    this.saving.set(true);
    this.failure.set(undefined);
    try {
      const data = new FormData();
      data.append('image', await crop.crop(PICTURE_SIZE), 'avatar.png');
      // It is cut here already, so the back end takes the whole of it.
      data.append('x', '0');
      data.append('y', '0');
      data.append('width', String(PICTURE_SIZE));
      data.append('height', String(PICTURE_SIZE));
      await firstValueFrom(this.http.put('/api/me/avatar', data));
      this.dialog.close(true);
    } catch (error) {
      this.failure.set(fieldMessagesOf(error)['image'] ?? messageOf(error));
    } finally {
      this.saving.set(false);
    }
  }
}
