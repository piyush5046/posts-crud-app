import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { HttpTestingController } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { EditComponent } from './edit.component';

@Component({ template: '' })
class PostIndexTestComponent {}

describe('EditComponent', () => {
  let component: EditComponent;
  let harness: RouterTestingHarness;
  let httpTestingController: HttpTestingController;
  let router: Router;
  const post = { id: 7, title: 'Original title', body: 'Original body' };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditComponent],
      providers: [
        provideRouter([
          { path: 'post/:postId/edit', component: EditComponent },
          { path: 'post/index', component: PostIndexTestComponent },
        ]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    harness = await RouterTestingHarness.create();
    component = await harness.navigateByUrl('/post/7/edit', EditComponent);
    httpTestingController
      .expectOne('http://localhost:8080/api/posts/7')
      .flush(post);
    harness.detectChanges();
  });

  afterEach(() => httpTestingController.verify());

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads the selected post into the form', () => {
    expect(component.post()).toEqual(post);
    expect(component.form.getRawValue()).toEqual({
      title: 'Original title',
      body: 'Original body',
    });
  });

  it('updates the post and returns to the post list', async () => {
    component.form.setValue({ title: 'Updated title', body: 'Updated body' });

    component.submit();

    const request = httpTestingController.expectOne('http://localhost:8080/api/posts/7');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toBe(
      JSON.stringify({ id: 7, title: 'Updated title', body: 'Updated body' }),
    );
    request.flush({ id: 7, title: 'Updated title', body: 'Updated body' });
    await harness.fixture.whenStable();

    expect(router.url).toBe('/post/index');
  });

  it('does not send an update when the form is invalid', () => {
    component.form.controls.title.setValue('');

    component.submit();

    httpTestingController.expectNone('http://localhost:8080/api/posts/7');
  });
});
