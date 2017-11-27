import React from 'react';
import RoleListSearch from "./RoleListSearch";
import RoleListResult from "./RoleListResult";
import RoleRelateUserModal from "./RoleRelateUserModal";
import RoleRelatePermModal from "./RoleRelatePermModal";
import RoleEditModal from "./RoleEditModal";

class RoleList extends React.Component {

  render() {
    return (
      <div>
        <RoleListSearch  {...this.props} />
        <RoleListResult { ...this.props } />
        <RoleEditModal { ...this.props } />
        <RoleRelateUserModal {...this.props} />
        <RoleRelatePermModal {...this.props} />
      </div>
    );
  }
}

export default RoleList;
