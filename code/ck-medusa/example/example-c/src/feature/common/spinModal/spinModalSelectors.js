/**
 * 公共的过度形式的模态框 Selector
 */
import { createSelector } from 'reselect';
import { SM_DEFAULT_TYPE } from './componentsTypes';

const modalsSelector = state => state.spinModals;

// type selector , 如果 props 或 props.type 无值，则使用 默认类型 SM_DEFAULT_TYPE
const spinModalTypeSelector = (_, props) => (!props || !props.spinModalType ? SM_DEFAULT_TYPE : props.spinModalType);

export const modalSelector = createSelector(modalsSelector, spinModalTypeSelector, (modals, type) => modals.get(type));

export const modalVisibleSelector = createSelector(modalSelector, modal => (!!modal && !!modal.visible));
