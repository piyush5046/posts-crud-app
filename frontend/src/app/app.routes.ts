import { Routes } from '@angular/router';
import { IndexComponent } from './post/index/index.component';
import { ViewComponent } from './post/view/view.component';
import { CreateComponent } from './post/create/create.component';
import { EditComponent } from './post/edit/edit.component';
import { LoginComponent } from './auth/login.component';
import { RegisterComponent } from './auth/register.component';
import { authGuard } from './auth/auth.guard';

export const routes: Routes = [
    { path: '', redirectTo: 'post/index', pathMatch: 'full' },
    { path: 'login', component: LoginComponent },
    { path: 'register', component: RegisterComponent },
    { path: 'post', redirectTo: 'post/index', pathMatch: 'full' },
    { path: 'post/index', component: IndexComponent, canActivate: [authGuard] },
    { path: 'post/:postId/view', component: ViewComponent, canActivate: [authGuard] },
    { path: 'post/create', component: CreateComponent, canActivate: [authGuard] },
    { path: 'post/:postId/edit', component: EditComponent, canActivate: [authGuard] }
];
