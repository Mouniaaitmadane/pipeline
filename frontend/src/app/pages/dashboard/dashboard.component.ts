import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { Pipeline, PipelineService } from '../../services/pipeline.service';
import { Client, ClientService } from '../../services/client.service';


@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, HttpClientModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {

  pipelines: Pipeline[] = [];
  clients: Client[] = [];

  totalOpportunites = 0;
  totalSignes = 0;
  conversionRate = 0;

  pipelineDistribution: { [key: string]: number } = {};
  monthlySigned: { [month: string]: number } = {};


  constructor(
    private pipelineService: PipelineService,
    private clientService: ClientService
  ) { }

  ngOnInit(): void {
    this.loadData();
  }

  loadData() {
    this.pipelineService.getAll().subscribe(pipelines => {
      this.pipelines = pipelines;
      this.calculatePipelineStats();
    });

    this.clientService.getAll().subscribe(clients => {
      this.clients = clients;
    });
  }

  calculatePipelineStats() {

    this.totalOpportunites = this.pipelines.length;
    this.totalSignes = this.pipelines.filter(p => p.etape === 'SIGNE').length;

    // Conversion Rate
    this.conversionRate = this.totalOpportunites > 0
      ? Math.round((this.totalSignes / this.totalOpportunites) * 100)
      : 0;

    // Distribution per stage
    this.pipelineDistribution = {};
    this.pipelines.forEach(p => {
      const stage = p.etape;
      this.pipelineDistribution[stage] =
        (this.pipelineDistribution[stage] || 0) + 1;
    });

    // Monthly Signed
    this.monthlySigned = {};
    this.pipelines
      .filter(p => p.etape === 'SIGNE' && p.dateMiseAJour)
      .forEach(p => {
        const date = new Date(p.dateMiseAJour!);
        const monthYear = date.toLocaleString('default', { month: 'long', year: 'numeric' }).toUpperCase();

        this.monthlySigned[monthYear] = (this.monthlySigned[monthYear] || 0) + 1;
      });

  }

}
