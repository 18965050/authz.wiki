import React from 'react';
import { bindActionCreators } from 'redux';
import { connect } from 'react-redux';
import { Col, Row, Spin } from 'antd';

import authHelper from '../../authHelper';
import './RoleListView.less';
import RoleList from './RoleList';

import {
  roleSelector,
  editSelector,
  permSelector,
  userSelector,
  searchSelector,
  resultSelector,
  loadingSelector,
} from './redux/selectors';

import {
  onRoleSearchSubmit,
  onRoleSearchChange,
  onRoleEditInitial,
  onRoleEditSubmit,
  onRoleEditChange,
  onRoleRelatePermChange,
  onRoleRelateUserChange,
  onRoleStatusChange,
  onRoleResultSelect,
  onRoleRelateUserInit,
  onRoleRelateUserSubmit,
  onRoleRelatePermsInit,
  onRoleRelatePermSubmit,
  onBatchRoleRelatePermsInit,
  onBatchRolePermRelateSubmit,
} from './redux/actions';

const pmsModules = authHelper.pmsModules;
const hasPermissionHOC = pmsModules.hasPermissionHOC;

/**
 * 主页
 */
class RoleListView extends React.Component {

  static propTypes = {};

  shouldComponentUpdate(nextProps, nextState) {
    return this.props.role !== nextProps.role;
  }

  componentWillMount() {
    this.props.onRoleSearchSubmit();
  }

  render() {
    return (
      <Spin spinning={this.props.loading}>
        <Row type="flex" justify="center" align="middle">
          <Col span={24}>
            <RoleList {...this.props} />
          </Col>
        </Row>
      </Spin>
    );
  }
}

function mapStateToProps(state, ownProps) {
  return {
    role: roleSelector(state),
    edit: editSelector(state),
    perm: permSelector(state),
    user: userSelector(state),
    search: searchSelector(state),
    result: resultSelector(state),
    loading: loadingSelector(state),
  };
}

function mapDispatchToProps(dispatch) {
  return {
    onRoleSearchSubmit: bindActionCreators(onRoleSearchSubmit, dispatch),
    onRoleSearchChange: bindActionCreators(onRoleSearchChange, dispatch),
    onRoleStatusChange: bindActionCreators(onRoleStatusChange, dispatch),
    onRoleEditInitial: bindActionCreators(onRoleEditInitial, dispatch),
    onRoleEditChange: bindActionCreators(onRoleEditChange, dispatch),
    onRoleEditSubmit: bindActionCreators(onRoleEditSubmit, dispatch),
    onRoleRelatePermChange: bindActionCreators(onRoleRelatePermChange, dispatch),
    onRoleRelateUserChange: bindActionCreators(onRoleRelateUserChange, dispatch),
    onRoleResultSelect: bindActionCreators(onRoleResultSelect, dispatch),
    onRoleRelateUserInit: bindActionCreators(onRoleRelateUserInit, dispatch),
    onRoleRelateUserSubmit: bindActionCreators(onRoleRelateUserSubmit, dispatch),
    onRoleRelatePermsInit: bindActionCreators(onRoleRelatePermsInit, dispatch),
    onRoleRelatePermSubmit: bindActionCreators(onRoleRelatePermSubmit, dispatch),
    onBatchRoleRelatePermsInit: bindActionCreators(onBatchRoleRelatePermsInit, dispatch),
    onBatchRolePermRelateSubmit: bindActionCreators(onBatchRolePermRelateSubmit, dispatch),
  };
}

RoleListView = connect(mapStateToProps, mapDispatchToProps)(RoleListView);
export default hasPermissionHOC('auth:admin:view')(RoleListView);
