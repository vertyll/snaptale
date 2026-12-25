import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { TranslateLoader } from '@ngx-translate/core';
import { map, Observable } from 'rxjs';

type Catalogue = Record<string, string>;

interface CatalogueResponse {
  entries: Catalogue;
}

/** The back end's catalogue, which holds every text of SnapTale. */
@Injectable()
export class CatalogueLoader implements TranslateLoader {
  private readonly http = inject(HttpClient);

  getTranslation(language: string): Observable<Catalogue> {
    return this.http.get<CatalogueResponse>(`/api/translations/${language}`).pipe(map(({ entries }) => entries));
  }
}
