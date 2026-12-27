import { HttpErrorResponse } from '@angular/common/http';
import { Subject } from 'rxjs';
import { CursorList, CursorPage } from './cursor-list';

interface Item {
  id: string;
  text?: string;
}

describe('CursorList', () => {
  /** A list whose parts the test sends itself, and the addresses it was asked for. */
  function create() {
    const asked: string[] = [];
    let answer = new Subject<CursorPage<Item>>();
    const list = new CursorList<Item>('a', address => {
      asked.push(address);
      answer = new Subject();
      return answer;
    });
    return {
      list,
      asked,
      ids: () => list.items().map(({ id }) => id),
      send(next: string | undefined, ...ids: string[]) {
        answer.next({ items: ids.map(id => ({ id })), next });
        answer.complete();
      },
      fail: () => answer.error(new HttpErrorResponse({ status: 503 })),
    };
  }

  it('loads a part after another, each once, until there is no more', () => {
    const { list, asked, ids, send } = create();
    list.start();
    list.loadMore();
    expect([list.loading(), asked]).toEqual([true, ['a']]);

    send('b', '1', '2');
    list.start();
    list.loadMore();
    send(undefined, '3');
    list.loadMore();

    expect(asked).toEqual(['a', 'b']);
    expect(ids()).toEqual(['1', '2', '3']);
    expect([list.loading(), list.hasMore(), list.empty()]).toEqual([false, false, false]);
  });

  it('is empty only once that is known', () => {
    const { list, send } = create();
    list.start();
    expect(list.empty()).toBe(false);

    send(undefined);
    expect(list.empty()).toBe(true);
  });

  it('keeps what it has after a failure, and goes on from there', () => {
    const { list, asked, ids, send, fail } = create();
    list.start();
    send('b', '1');
    list.loadMore();
    fail();
    expect([list.failure()?.code, ids()]).toEqual(['errors.status.503', ['1']]);

    list.loadMore();
    expect(list.failure()).toBeUndefined();
    send(undefined, '2');
    expect([asked, ids()]).toEqual([
      ['a', 'b', 'b'],
      ['1', '2'],
    ]);
  });

  it('shows what it had until it is loaded anew', () => {
    const { list, ids, send } = create();
    list.start();
    send('b', '1', '2');
    list.refresh();
    expect([list.refreshing(), ids()]).toEqual([true, ['1', '2']]);

    send('c', '3');
    expect([list.refreshing(), ids(), list.hasMore()]).toEqual([false, ['3'], true]);
  });

  it('is changed in place', () => {
    const { list, ids, send } = create();
    list.start();
    send(undefined, '1', '2');

    list.addFirst({ id: '3' });
    list.addFirst({ id: '2' });
    list.replace({ id: '1', text: 'new' });
    list.remove('3');

    expect(ids()).toEqual(['2', '1']);
    expect(list.items()[1]?.text).toBe('new');
  });
});
