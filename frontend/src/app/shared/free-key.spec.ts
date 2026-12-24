import { isFreeKey } from './free-key';

describe('isFreeKey', () => {
  function press(html: string): boolean {
    document.body.innerHTML = html;
    let free = false;
    const event = new KeyboardEvent('keydown', { key: 'l', bubbles: true });
    document.addEventListener('keydown', pressed => (free = isFreeKey(pressed)), { once: true });
    document.querySelector('.target')?.dispatchEvent(event);
    return free;
  }

  it('leaves a key to a field and a dialog, and takes it elsewhere', () => {
    expect(press('<textarea class="target"></textarea>')).toBe(false);
    expect(press('<div role="dialog"><button class="target"></button></div>')).toBe(false);
    expect(press('<main class="target"></main>')).toBe(true);
  });
});
