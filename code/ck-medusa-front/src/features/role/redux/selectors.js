import { createSelector } from 'reselect';

export const roleSelector = state => state.role;

export const searchSelector = createSelector(roleSelector, role => (role.search));
export const resultSelector = createSelector(roleSelector, role => (role.result));
export const editSelector = createSelector(roleSelector, role => (role.edit));
export const permSelector = createSelector(roleSelector, role => (role.perm));
export const userSelector = createSelector(roleSelector, role => (role.user));
export const loadingSelector = createSelector(roleSelector, role => (role.loading));

