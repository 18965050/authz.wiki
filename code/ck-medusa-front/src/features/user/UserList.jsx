import React from 'react';
import UserListFilter from './UserListFilter';
import UserListResult from './UserListResult';
import UserRelateRoleModal from './UserRelateRoleModal';
import UserEditModal from './UserEditModal';
import PasswordModal from './PasswordModal';

class UserList extends React.Component {
  render() {
    return (
      <div>
        <UserListFilter {...this.props} />
        <UserListResult { ...this.props } />
        <UserRelateRoleModal {...this.props} />
        <UserEditModal { ...this.props } />
        <PasswordModal { ...this.props } />
      </div>
    );
  }
}

export default UserList;
