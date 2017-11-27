import React from "react";
import { bindActionCreators } from "redux";
import { connect } from "react-redux";
import { Row, Col } from "antd";
import PermList from "./PermList";

import authHelper from '../../authHelper';

import {
  permSelector,
  listSelector,
  listFilterSelector,
  listResultSelector,
  detailSelector,
  detailKeySelector,
  detailRolesSelector
} from "./redux/selectors";
import { onPermListFilterChange, onPermListSearch, onPermDetailKeyChange, onPermRolesSearch } from "./redux/actions";

const pmsModules = authHelper.pmsModules;
const hasPermissionHOC = pmsModules.hasPermissionHOC;

class PermListView extends React.Component {

  static propTypes = {};
  static defaultProps = {};

  render() {
    return (
      <Row type="flex" justify="center" align="middle">
        <Col span={24}>
          <PermList {...this.props} />
        </Col>
      </Row>
    );
  }
}

function mapStateToProps(state) {
  return {
    list: {
      filter: listFilterSelector(state),
      result: listResultSelector(state),
    },
    detail: {
      key: detailKeySelector(state),
      roles: detailRolesSelector(state)
    },
    perm: permSelector(state)
  };
}
function mapDispatchToProps(dispatch) {
  return {
    onPermListFilterChange: bindActionCreators(onPermListFilterChange, dispatch),
    onPermListSearch: bindActionCreators(onPermListSearch, dispatch),
    onPermDetailKeyChange: bindActionCreators(onPermDetailKeyChange, dispatch),
    onPermRolesSearch: bindActionCreators(onPermRolesSearch, dispatch),
  };
}
PermListView = connect(mapStateToProps, mapDispatchToProps)(PermListView);
export default hasPermissionHOC('auth:admin:view')(PermListView);
