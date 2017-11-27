import { createSelector, createStructuredSelector } from 'reselect';

export const userSelector = state => state.user;

export const listSelector = createSelector(userSelector, user => (user.list));
export const listResultSelector = createSelector(listSelector, list => (list.result));
export const listFilterSelector = createSelector(listSelector, list => (list.filter));

export const editSelector = createSelector(userSelector, user => (user.edit));
export const editRecordSelector = createSelector(editSelector, edit => (edit.record));

export const roleSelector = createSelector(userSelector, user => (user.role));
export const roleKeySelector = createSelector(roleSelector, role => (role.key));
export const roleSelectedListSelector = createSelector(roleSelector, role => (role.selectedList));
export const roleListSelector = createSelector(roleSelector, role => (role.list));
export const roleListResultSelector = createSelector(roleListSelector, list => (list.result));
export const roleListFilterSelector = createSelector(roleListSelector, list => (list.filter));

export const orgSelector = createSelector(userSelector, user => (user.org));
