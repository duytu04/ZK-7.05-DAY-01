import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { StatsComponent } from './features/stats/stats.component';
import { UploaderComponent } from './features/uploader/uploader.component';

@Component({
  selector: 'app-root',
  standalone: true,
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css'],
  imports: [CommonModule, StatsComponent, UploaderComponent]
})
export class AppComponent {}
