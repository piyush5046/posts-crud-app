import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { IndexComponent } from './index.component';

describe('IndexComponent', () => {
  let component: IndexComponent;
  let fixture: ComponentFixture<IndexComponent>;
  let httpTestingController: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IndexComponent],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(IndexComponent);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    httpTestingController
      .expectOne('http://localhost:8080/api/posts?page=0&size=10&search=&sort=NEWEST')
      .flush({
        content: [{ id: 1, title: 'Test title', body: 'Test body', tags: [] }],
        number: 0,
        size: 10,
        totalElements: 11,
        totalPages: 2,
        first: true,
        last: false,
      });
    fixture.detectChanges();
  });

  afterEach(() => httpTestingController.verify());

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders posts returned by the API', () => {
    const rows = fixture.nativeElement.querySelectorAll('tbody tr');

    expect(component.posts()).toHaveLength(1);
    expect(rows).toHaveLength(1);
    expect(rows[0].textContent).toContain('Test title');
  });

  it('searches titles across posts and resets pagination', () => {
    component.searchInput.set('travel');
    component.submitSearch();
    fixture.detectChanges();

    httpTestingController
      .expectOne(request =>
        request.url === 'http://localhost:8080/api/posts' &&
        request.params.get('page') === '0' &&
        request.params.get('search') === 'travel' &&
        request.params.get('sort') === 'NEWEST',
      )
      .flush({
        content: [{ id: 3, title: 'Travel notes', body: 'A trip', tags: ['travel'] }],
        number: 0,
        size: 10,
        totalElements: 1,
        totalPages: 1,
        first: true,
        last: true,
      });
    fixture.detectChanges();

    expect(component.searchTerm()).toBe('travel');
    expect(component.totalElements()).toBe(1);
    expect(fixture.nativeElement.textContent).toContain('Travel notes');
    expect(fixture.nativeElement.textContent).toContain('travel');
  });

  it('requests title A-Z sorting from the API', () => {
    component.changeSort('TITLE_ASC');
    fixture.detectChanges();

    httpTestingController
      .expectOne(request =>
        request.url === 'http://localhost:8080/api/posts' &&
        request.params.get('page') === '0' &&
        request.params.get('sort') === 'TITLE_ASC',
      )
      .flush({
        content: [{ id: 1, title: 'Alphabetical title', body: 'Body', tags: [] }],
        number: 0,
        size: 10,
        totalElements: 1,
        totalPages: 1,
        first: true,
        last: true,
      });
    fixture.detectChanges();

    expect(component.sortOrder()).toBe('TITLE_ASC');
    expect(fixture.nativeElement.textContent).toContain('Alphabetical title');
  });

  it('loads the next page when requested', () => {
    const nextButton = fixture.nativeElement.querySelector(
      '[aria-label="Next page"]',
    ) as HTMLButtonElement;

    nextButton.click();
    fixture.detectChanges();

    httpTestingController
      .expectOne('http://localhost:8080/api/posts?page=1&size=10&search=&sort=NEWEST')
      .flush({
        content: [{ id: 11, title: 'Page two title', body: 'Page two body', tags: [] }],
        number: 1,
        size: 10,
        totalElements: 11,
        totalPages: 2,
        first: false,
        last: true,
      });
    fixture.detectChanges();

    expect(component.currentPage()).toBe(1);
    expect(fixture.nativeElement.textContent).toContain('Page two title');
    expect(
      fixture.nativeElement.querySelector('[aria-label="Next page"]').disabled,
    ).toBe(true);
  });

  it('returns to the previous page when requested', () => {
    component.goToPage(1);
    fixture.detectChanges();
    httpTestingController
      .expectOne('http://localhost:8080/api/posts?page=1&size=10&search=&sort=NEWEST')
      .flush({
        content: [{ id: 11, title: 'Page two title', body: 'Page two body', tags: [] }],
        number: 1,
        size: 10,
        totalElements: 11,
        totalPages: 2,
        first: false,
        last: true,
      });
    fixture.detectChanges();

    const previousButton = fixture.nativeElement.querySelector(
      '[aria-label="Previous page"]',
    ) as HTMLButtonElement;
    previousButton.click();
    fixture.detectChanges();
    httpTestingController
      .expectOne('http://localhost:8080/api/posts?page=0&size=10&search=&sort=NEWEST')
      .flush({
        content: [{ id: 1, title: 'Test title', body: 'Test body', tags: [] }],
        number: 0,
        size: 10,
        totalElements: 11,
        totalPages: 2,
        first: true,
        last: false,
      });
    fixture.detectChanges();

    expect(component.currentPage()).toBe(0);
    expect(fixture.nativeElement.textContent).toContain('Test title');
  });

  it('does not delete a post when the confirmation is cancelled', () => {
    const confirmSpy = vi.spyOn(window, 'confirm').mockReturnValue(false);

    component.deletePost(1);

    expect(confirmSpy).toHaveBeenCalledWith(
      'Are you sure you want to delete this post? This action cannot be undone.',
    );
    httpTestingController.expectNone(request => request.method === 'DELETE');
    expect(component.posts()).toHaveLength(1);
  });

  it('deletes a post after confirmation and reloads the list', () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    component.deletePost(1);

    httpTestingController
      .expectOne(request =>
        request.method === 'DELETE' &&
        request.url === 'http://localhost:8080/api/posts/1',
      )
      .flush(null);
    httpTestingController
      .expectOne('http://localhost:8080/api/posts?page=0&size=10&search=&sort=NEWEST')
      .flush({
        content: [],
        number: 0,
        size: 10,
        totalElements: 0,
        totalPages: 0,
        first: true,
        last: true,
      });

    expect(component.posts()).toHaveLength(0);
  });

  it('shows the empty state without pagination when there are no posts', () => {
    component.loadPosts(0);
    fixture.detectChanges();
    httpTestingController
      .expectOne('http://localhost:8080/api/posts?page=0&size=10&search=&sort=NEWEST')
      .flush({
        content: [],
        number: 0,
        size: 10,
        totalElements: 0,
        totalPages: 0,
        first: true,
        last: true,
      });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('No posts found.');
    expect(
      fixture.nativeElement.querySelector('[aria-label="Posts pagination"]'),
    ).toBeNull();
  });
});
