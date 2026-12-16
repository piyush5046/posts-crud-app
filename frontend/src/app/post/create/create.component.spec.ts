import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { CreateComponent } from './create.component';

@Component({ template: '' })
class PostIndexTestComponent {}

describe('CreateComponent', () => {
  let component: CreateComponent;
  let fixture: ComponentFixture<CreateComponent>;
  let httpTestingController: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateComponent, PostIndexTestComponent],
      providers: [
        provideRouter([{ path: 'post/index', component: PostIndexTestComponent }]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateComponent);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    await fixture.whenStable();
  });

  afterEach(() => httpTestingController.verify());

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('submits comma-separated tags as a normalized list', () => {
    component.form.setValue({
      title: 'Tagged post',
      body: 'Post body',
      tags: ' work, travel, Work ',
    });

    component.submit();

    const request = httpTestingController.expectOne('http://localhost:8080/api/posts');
    expect(request.request.body).toEqual({
      title: 'Tagged post',
      body: 'Post body',
      tags: ['work', 'travel'],
    });
    request.flush({ id: 1, title: 'Tagged post', body: 'Post body', tags: ['work', 'travel'] });
  });

  it('prevents submission when a tag is too long', () => {
    component.form.setValue({
      title: 'Tagged post',
      body: 'Post body',
      tags: 'x'.repeat(31),
    });

    component.submit();

    expect(component.tagsError).toBe('Each tag must be 30 characters or fewer.');
    httpTestingController.expectNone('http://localhost:8080/api/posts');
  });

  it('prevents submission when there are more than ten unique tags', () => {
    component.form.setValue({
      title: 'Tagged post',
      body: 'Post body',
      tags: 'one, two, three, four, five, six, seven, eight, nine, ten, eleven',
    });

    component.submit();

    expect(component.tagsError).toBe('Use no more than 10 unique tags.');
    httpTestingController.expectNone('http://localhost:8080/api/posts');
  });
});
