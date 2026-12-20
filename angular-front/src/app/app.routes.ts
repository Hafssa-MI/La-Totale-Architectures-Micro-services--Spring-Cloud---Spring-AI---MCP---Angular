import { Routes } from '@angular/router';
import {AccountsComponent} from './accounts/accounts.component';
import {BotUiComponent} from './bot-ui/bot-ui.component';
import {ClientsComponent} from './clients/clients.component';
import {CreditNewComponent} from './credit-new/credit-new.component';
import {CreditMineComponent} from './credit-mine/credit-mine.component';
import {AdvisorRequestsComponent} from './advisor-requests/advisor-requests.component';
import {AdvisorDashboardComponent} from './advisor-dashboard/advisor-dashboard.component';
import {HomeComponent} from './home/home.component';
import {roleGuard} from './guards/role.guard';

export const routes: Routes = [
  {path:"", component:HomeComponent, pathMatch:"full"},
  {path:"accounts", component:AccountsComponent},
  {path:"bot", component:BotUiComponent},
  {path:"clients", component:ClientsComponent},
  {path:"credit/new", component:CreditNewComponent, canActivate:[roleGuard('CLIENT')]},
  {path:"credit/mine", component:CreditMineComponent, canActivate:[roleGuard('CLIENT')]},
  {path:"advisor/requests", component:AdvisorRequestsComponent, canActivate:[roleGuard('ADVISOR')]},
  {path:"advisor/dashboard", component:AdvisorDashboardComponent, canActivate:[roleGuard('ADVISOR')]},
  {path:"**", redirectTo:""}
];
