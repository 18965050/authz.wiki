import React from 'react';
import { bindActionCreators } from 'redux';
import { connect } from 'react-redux';
import { Col, Row } from 'antd';

import authHelper from '../../authHelper';
import './UserListView.less';
import UserList from './UserList';
import {
  onRoleListSearch,
  onUserRelateRoleChange,
  onRoleListFilterChange,
  onRoleSelectedListSearch,
  onUserBindRolesChange
} from './redux/roleActions';
import {
  userSelector,
  listFilterSelector,
  listResultSelector,
  editRecordSelector,
  roleKeySelector,
  roleSelectedListSelector,
  roleListFilterSelector,
  roleListResultSelector,
  orgSelector
} from './redux/selectors';
import {
  onUserEdit,
  onUserListFilterInit,
  onUserListFilterChange,
  onUserListSearch,
  onUserEditChange,
  onUserEditPwdChange,
  onUserStatusChange,
  onOrgListSearch
} from './redux/actions';

const pmsModules = authHelper.pmsModules;
const hasPermissionHOC = pmsModules.hasPermissionHOC;

/**
 * 主页
 */
class UserListView extends React.Component {

  static propTypes = {};
  static defaultProps = {};

  render() {
    return (
      <Row type="flex" justify="center" align="middle">
        <Col span={24}>
          <UserList {...this.props} />
        </Col>
      </Row>
    );
  }
}

function mapStateToProps(state) {
  return {
    list: {
      filter: listFilterSelector(state),
      result: listResultSelector(state)
    },
    edit: {
      record: editRecordSelector(state)
    },
    role: {
      list: {
        filter: roleListFilterSelector(state),
        result: roleListResultSelector(state)
      },
      selectedList: roleSelectedListSelector,
      key: roleKeySelector(state)
    },
    org: orgSelector(state),
    user: userSelector(state)
  };
}

function mapDispatchToProps(dispatch) {
  return {
    onUserStatusChange: bindActionCreators(onUserStatusChange, dispatch),
    onUserListFilterInit: bindActionCreators(onUserListFilterInit, dispatch),
    onUserListFilterChange: bindActionCreators(onUserListFilterChange, dispatch),
    onUserListSearch: bindActionCreators(onUserListSearch, dispatch),
    onUserEdit: bindActionCreators(onUserEdit, dispatch),
    onUserEditChange: bindActionCreators(onUserEditChange, dispatch),
    onUserEditPwdChange: bindActionCreators(onUserEditPwdChange, dispatch),
    onUserRelateRoleChange: bindActionCreators(onUserRelateRoleChange, dispatch),
    onRoleListSearch: bindActionCreators(onRoleListSearch, dispatch),
    onRoleListFilterChange: bindActionCreators(onRoleListFilterChange, dispatch),
    onRoleSelectedListSearch: bindActionCreators(onRoleSelectedListSearch, dispatch),
    onUserBindRolesChange: bindActionCreators(onUserBindRolesChange, dispatch),
    onOrgListSearch: bindActionCreators(onOrgListSearch, dispatch)
  };
}

UserListView = connect(mapStateToProps, mapDispatchToProps)(UserListView);
export default hasPermissionHOC('auth:admin:view')(UserListView);
