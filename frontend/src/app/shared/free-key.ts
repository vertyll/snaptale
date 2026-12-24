/** Whether a key was pressed for the page, not in a field, on a control that takes it itself, or in a dialog. */
export function isFreeKey(event: Event): boolean {
  const { target } = event;
  const taken = 'input, textarea, [role=menu], [role=dialog], [role=alertdialog], [role=tablist]';
  return !event.defaultPrevented && target instanceof Element && !target.closest(taken);
}
