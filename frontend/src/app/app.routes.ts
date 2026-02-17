import { Routes } from '@angular/router';
import { ClientsComponent } from './pages/clients/clients.component';
import { PipelineComponent } from './pages/pipeline/pipeline.component';
import { PolicesComponent } from './pages/polices/polices.component';
import { ProspectsComponent } from './pages/prospects/prospects.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';

export const routes: Routes = [
    { path: 'clients', component: ClientsComponent },
    { path: 'prospects', component: ProspectsComponent },
    { path: 'polices', component: PolicesComponent },
    { path: 'pipeline', component: PipelineComponent },
    { path: '', component: DashboardComponent }
];
