import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Message } from './components/message/message';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Message],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  protected readonly title = signal('frontend');
}
