import React, { PropTypes } from 'react';
import { Tree } from 'antd';
const TreeNode = Tree.TreeNode;
import { toNodeData, filterNodeData, toTreeNode } from './redux/relatePerm';

export default class RoleRelatePermTree extends React.Component {
  static propTypes = {}

  componentWillMount() {
    this.props.onRoleRelatePermsInit({ roleId: this.props.roleId });
  }

  render() {
    const { perm } = this.props;
    const checkedKeys = (perm.checkedKeys || []).map(v => `p:${v}`);
    return (
      <Tree showLine>
        {toTreeNode(filterNodeData(toNodeData(perm.list || []), checkedKeys))}
      </Tree>
    );
  }
}
