import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, signal } from '@angular/core';
import { ApiService } from '../../shared/api.service';
import { DashboardSummary } from '../../shared/models';

@Component({
  selector: 'app-stats',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './stats.component.html',
  styleUrls: ['./stats.component.css']
})
export class StatsComponent implements OnInit {
  private readonly summarySignal = signal<DashboardSummary | null>(null);

  readonly statusEntries = computed(() => {
    const summary = this.summarySignal();
    if (!summary) {
      return [];
    }
    return Object.entries(summary.statuses);
  });

  readonly typeEntries = computed(() => {
    const summary = this.summarySignal();
    if (!summary) {
      return [];
    }
    return Object.entries(summary.types);
  });

  readonly recentDocuments = this.api.latestDocuments();

  loading = false;

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.loading = true;
    this.api.fetchSummary().subscribe({
      next: summary => this.summarySignal.set(summary),
      error: () => this.loading = false,
      complete: () => this.loading = false
    });
    this.api.fetchDocuments().subscribe();
  }
}
