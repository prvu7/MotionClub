import { Injectable } from '@angular/core';
import { Subject, Observable } from 'rxjs';
import { environment } from '../../environments/environment';

declare const google: {
  accounts: {
    id: {
      initialize: (config: {
        client_id: string;
        callback: (response: { credential: string }) => void;
        ux_mode?: 'popup' | 'redirect';
        auto_select?: boolean;
      }) => void;
      renderButton: (
        parent: HTMLElement,
        options: {
          type?: 'standard' | 'icon';
          theme?: 'outline' | 'filled_blue' | 'filled_black';
          size?: 'large' | 'medium' | 'small';
          text?: 'signin_with' | 'signup_with' | 'continue_with' | 'signin';
          shape?: 'rectangular' | 'pill' | 'circle' | 'square';
          logo_alignment?: 'left' | 'center';
          width?: number | string;
        }
      ) => void;
    };
  };
};

@Injectable({
  providedIn: 'root',
})
export class GoogleAuth {

  private initialized = false;

  private credentialSubject = new Subject<string>();

  renderButton(host: HTMLElement): void {
    if (typeof google === 'undefined') {
      console.error('Google Identity Services SDK not loaded. Check index.html.');
      return;
    }

    if (!this.initialized) {
      google.accounts.id.initialize({
        client_id: environment.googleClientId,
        callback: (response) => this.handleCredential(response),
        ux_mode: 'popup',
        auto_select: false,
      });
      this.initialized = true;
    }

    google.accounts.id.renderButton(host, {
      type: 'standard',
      theme: 'outline',
      size: 'large',
      text: 'continue_with',
      shape: 'pill',
      logo_alignment: 'left',
      width: 360,
    });
  }

  get credentials$(): Observable<string> {
    return this.credentialSubject.asObservable();
  }

  private handleCredential(response: { credential: string }): void {
    if (response?.credential) {
      this.credentialSubject.next(response.credential);
    }
  }
}