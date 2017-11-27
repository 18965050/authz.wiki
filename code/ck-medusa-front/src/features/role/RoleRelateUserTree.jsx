import React, { PropTypes } from 'react';
import { Tree } from 'antd';
const TreeNode = Tree.TreeNode;
import { toNodeData, filterNodeData, toTreeNode } from './redux/relateUser';

export default class RoleRelateUserTree extends React.Component {
  static propTypes = {}

  componentWillMount() {
    this.props.onRoleRelateUserInit({ roleId: this.props.roleId });
  }

  render() {
    const { user } = this.props;
    const checkedKeys = (user.checkedKeys || []).map(v => `u:${v}`);
    return (
      <Tree showLine>
        {toTreeNode(filterNodeData(toNodeData(user.list || []), checkedKeys))}
      </Tree>
    );
  }
}
