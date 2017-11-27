import { createSelector } from 'reselect';

export const permSelector = state => state.perm;

export const listSelector = createSelector(permSelector, perm => (perm.list));
export const listFilterSelector = createSelector(listSelector, list => (list.filter));
export const listResultSelector = createSelector(listSelector, list => (list.result));

export const detailSelector = createSelector(permSelector, perm => (perm.detail));
export const detailKeySelector = createSelector(detailSelector, detail => (detail.key));
export const detailRolesSelector = createSelector(detailSelector, detail => (detail.roles));

