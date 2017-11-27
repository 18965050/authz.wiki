import { createAction } from 'redux-actions';
import { message, Modal, notification } from "antd";

import { messageBizError } from '../../../common/apiutils/errorUtils';
import {
  getRoleList,
  enableRole,
  disableRole,
  addRole,
  updateRole,
  getOrgnzList,
  getRoleUsers,
  roleRelateUsers,
  getPermswWithModulesList,
  getRolePerms,
  rolePermsRelate,
  batchRolePermRelate,
} from '../../../api/role';

import {
  ROLE_SEARCH,
  ROLE_SEARCH_CHANGE,
  ROLE_SEARCH_SUCCESS,
  ROLE_SEARCH_FAILURE,
  ROLE_LIST_LOADING,
  ROLE_LIST_LOADING_END,
  ROLE_RESULT_SELECT,
  ROLE_EDIT_CHANGE,
  ROLE_RELATE_PERM_CHANGE,
  ROLE_RELATE_USER_CHANGE,
  ROLE_STATUS_ENABLE,
} from './constants';

export const onRoleListLoading = createAction(ROLE_LIST_LOADING);
export const onRoleListLoadingEnd = createAction(ROLE_LIST_LOADING_END);

// 角色列表搜索
export const onRoleSearch = createAction(ROLE_SEARCH);
export const onRoleSearchChange = createAction(ROLE_SEARCH_CHANGE);
export const onRoleSearchSuccess = createAction(ROLE_SEARCH_SUCCESS);
export const onRoleSearchFailure = createAction(ROLE_SEARCH_FAILURE);

export function onRoleSearchSubmit(parms) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    dispatch(onRoleSearch());
    getRoleList({ data: { ...parms } }, (data) => {
      dispatch(onRoleListLoadingEnd());
      dispatch(onRoleSearchSuccess({ data }));
    }, (err) => {
      dispatch(onRoleListLoadingEnd());
      dispatch(onRoleSearchFailure());
      return messageBizError(err);
    });
  };
}

export const onRoleResultSelect = createAction(ROLE_RESULT_SELECT);

// 添加修改角色
export const onRoleEditChange = createAction(ROLE_EDIT_CHANGE);

export function onRoleEditInitial({ roleId, name, key, type, status, description }) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    dispatch(onRoleEditChange({
      roleId: roleId,
      name: name,
      key: key,
      type: type,
      status: status,
      description: description,
      visible: true
    }))
    dispatch(onRoleListLoadingEnd());
  };
}

export function onRoleEditSubmit(parms, dispatchCallBack) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    const editRole = !!parms.roleId ? updateRole : addRole;
    editRole({ data: { ...parms } }, (data) => {
      setTimeout(() => {
        dispatch(onRoleListLoadingEnd());
        dispatchCallBack({ suc: data });
      }, 1000);
    }, (err) => {
      dispatch(onRoleListLoadingEnd());
      return messageBizError(err);
    });
  };
}

// 角色启用/启用
export function onRoleStatusChange({ roleId, status }, dispatchCallBack) {
  return (dispatch) => {
    Modal.confirm({
      content: `是否${status == ROLE_STATUS_ENABLE ? '启动' : '禁用'}？`,
      onOk: () => {
        dispatch(onRoleListLoading());
        const roleStatusApi = status === ROLE_STATUS_ENABLE ? enableRole : disableRole;
        roleStatusApi({ data: { roleId, status } }, (res) => {
          setTimeout(() => {
            dispatch(onRoleListLoadingEnd());
            dispatchCallBack({ suc: res });
          }, 1000);
        }, (e) => {
          dispatch(onRoleListLoadingEnd());
          return messageBizError(e);
        });
      },
    });
  };
}

// 关联用户
export function onRoleRelateUserInit(role, dispatchCallBack) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    const organizePromise = new Promise((resolve, reject) => {
      getOrgnzList({}, res => {
        dispatch(onRoleRelateUserChange({list: res}));
        resolve({ suc: res });
      }, err => {
        reject({ suc: false, rsObj: [err.msg || err.message] });
      })
    });
    const roleUsersPromise = new Promise((resolve, reject) => {
      getRoleUsers({ data: { roleId: role.roleId, roleName: role.name } }, res => {
        resolve({ suc: res });
        dispatch(onRoleRelateUserChange({ roleId: role.roleId, roleName: role.name, checkedKeys: res }));
      }, err => {
        reject({ suc: false, rsObj: [err.msg || err.message] });
      })
    });
    Promise.all([organizePromise, roleUsersPromise]).then(res => {
      dispatch(onRoleListLoadingEnd());
      if (dispatchCallBack) {
        dispatchCallBack();
      }
    }, rej => {
      dispatch(onRoleListLoadingEnd());
      if (rej && !rej.suc && rej.rsObj) {
        rej.rsObj.forEach((msg) => {
          notification.error({
            message: '失败!!',
            description: msg,
            duration: 2.5,
          });
        });
      }
    });
  };
}

export const onRoleRelateUserChange = createAction(ROLE_RELATE_USER_CHANGE);

export function onRoleRelateUserSubmit({ roleId, userIds }, dispatchCallBack) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    roleRelateUsers({data: { roleId, userIds }}, res => {
      setTimeout(() => {
        dispatch(onRoleListLoadingEnd());
        dispatch(onRoleRelateUserChange({ visible: false }));
        dispatchCallBack({ suc: res });
        message.success(`提交成功！`);
      }, 1000);
    }, e => {
      dispatch(onRoleListLoadingEnd());
      new messageBizError(e, dispatchCallBack);
    })
  };
}

// 绑定权限||批量增加权限
export const onRoleRelatePermChange = createAction(ROLE_RELATE_PERM_CHANGE);

export function onRoleRelatePermsInit(role, dispatchCallBack) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    const allPermsPromise = new Promise((resolve, reject) => {
      getPermswWithModulesList({}, res => {
        dispatch(onRoleRelatePermChange({ list: res }));
        resolve({ suc: res });
      }, err => {
        reject({ suc: false, rsObj: [err.msg || err.message] });
      })
    });
    const rolePermsPromise = new Promise((resolve, reject) => {
      getRolePerms({ data: { roleId: role.roleId, roleName: role.name } }, res => {
        resolve({ suc: res });
        dispatch(onRoleRelatePermChange({ roleId: role.roleId, roleName: role.name, checkedKeys: res }));
      }, err => {
        reject({ suc: false, rsObj: [err.msg || err.message] });
      })
    });
    Promise.all([allPermsPromise, rolePermsPromise]).then(res => {
      dispatch(onRoleListLoadingEnd());
      if (dispatchCallBack) {
        dispatchCallBack();
      }
    }, rej => {
      dispatch(onRoleListLoadingEnd());
      if (rej && !rej.suc && rej.rsObj) {
        rej.rsObj.forEach((msg) => {
          notification.error({
            message: '失败!!',
            description: msg,
            duration: 2.5,
          });
        });
      }
    });
  };
}

export function onBatchRoleRelatePermsInit() {
  return (dispatch) => {
    new Promise((resolve, reject) => {
      getPermswWithModulesList({}, res => {
        dispatch(onRoleRelatePermChange({ list: res }));
        resolve({ suc: res });
      }, err => {
        reject({ suc: false, rsObj: [err.msg || err.message] });
      })
    }).then(res => {
      dispatch(onRoleRelatePermChange({ visible: true, batch: true, checkedKeys: [] }));
    }, rej => {
      if (rej && !rej.suc && rej.rsObj) {
        rej.rsObj.forEach((msg) => {
          notification.error({
            message: '失败!!',
            description: msg,
            duration: 2.5,
          });
        });
      }
    });
  };
}

export function onRoleRelatePermSubmit({ roleId, permIds }, dispatchCallBack) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    rolePermsRelate({data: { roleId, permIds }}, res => {
      setTimeout(() => {
        dispatch(onRoleListLoadingEnd());
        dispatch(onRoleRelatePermChange({ visible: false }));
        dispatchCallBack({ suc: res });
        message.success(`提交成功！`);
      }, 1000);
    }, e => {
      dispatch(onRoleListLoadingEnd());
      new messageBizError(e, dispatchCallBack);
    })
  };
}

export function onBatchRolePermRelateSubmit({ roleIds, permIds }, dispatchCallBack) {
  return (dispatch) => {
    dispatch(onRoleListLoading());
    batchRolePermRelate({data: { roleIds, permIds }}, res => {
      setTimeout(() => {
        dispatch(onRoleListLoadingEnd());
        dispatch(onRoleRelatePermChange({ visible: false }));
        dispatchCallBack({ suc: res });
        message.success(`提交成功！`);
      }, 1000);
    }, e => {
      dispatch(onRoleListLoadingEnd());
      new messageBizError(e, dispatchCallBack);
    })
  };
}
