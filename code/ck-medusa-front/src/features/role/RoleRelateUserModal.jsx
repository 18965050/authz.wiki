import React, { PropTypes } from 'react';
import { Modal, Spin, Tree, Input, Icon, Tag, Row, Col } from 'antd';
const Search = Input.Search;
import { toNodeData, filterNodeData, leavesNodeData, toTreeNode } from './redux/relateUser';
import _ from 'lodash';

export default class RoleRelateUserModal extends React.Component {
  static propTypes = {}
  static propTypes = {}

  state = {
    allData: [],
    filterKey: '',
    findKeys: [],
    expandedKeys: [],
    loading: false,
  }

  shouldComponentUpdate(nextProps, nextState) {
    return this.props.user !== nextProps.user || this.state !== nextState || this.props.loading !== nextProps.loading;
  }

  componentWillReceiveProps(nextProps) {
    this.setState({
      allData: toNodeData(nextProps.user.list || []),
      checkedKeys: nextProps.user.users,
    });
  }

  handleOk = () => {
    const {roleId, checkedKeys} = this.props.user;
    this.props.onRoleRelateUserSubmit({ roleId: roleId, userIds: checkedKeys }, () => {});
  }

  onExpand = (expandedKeys) => {
    this.setState({
      expandedKeys,
      autoExpandParent: true,
    });
  }

  onFilter = (value) => {
    const findKeys = [];
    if (value.trim().length) {
      const search = data => data.map(item => {
        if (item.key.indexOf(value) > -1 || item.title.replace(/\s+/g, '').indexOf(value) > -1) {
          findKeys.push(item.key);
        }
        if (item.children) {
          search(item.children);
        }
      });
      search(this.state.allData)
    }
    this.setState({
      findKeys,
      filterKey: value,
      expandedKeys: findKeys,
    });
  }

  onCheck = (checkedKeys) => {
    this.props.onRoleRelateUserChange({ checkedKeys: checkedKeys.filter(v => v.startsWith('u:')).map(v => Number(v.split(':')[1])) });
  }

  onTagDelete = (key) => {
    const {onRoleRelateUserChange, user} = this.props;
    onRoleRelateUserChange({ checkedKeys: user.checkedKeys.filter(v => v !== key) });
  }

  render() {
    const { user, onRoleRelateUserChange, loading } = this.props;
    const nodes = toNodeData(user.list || []);
    const checkedKeys = (user.checkedKeys || []).map(v => `u:${v}`);
    const filterNodes = filterNodeData(toNodeData(user.list || []), checkedKeys);
    let findNodes = null;
    if (this.state.findKeys && this.state.findKeys.length) {
      findNodes = filterNodeData(nodes, [...this.state.findKeys, ...checkedKeys]);
    }
    const leaves = _.flattenDeep(leavesNodeData(filterNodes));
    return (
      <Modal
        title={<span><Icon type="team" />{ ` 关联 ${user.roleName} 的用户`}</span>}
        visible={ user.visible }
        onOk={this.handleOk}
        width={600}
        maskClosable={false}
        onCancel={() => onRoleRelateUserChange({ visible: false })}
      >
        <Spin spinning={loading}>
          <div>
            <div>
              <Search
                style={{ width: '100%' }}
                placeholder="请输入部门ID或名称、用户ID或名称"
                onChange={e => this.onFilter(e.target.value)}
              />
            </div>
            <div>&nbsp;</div>
            <div style={{ height: 320, overflow: 'auto' }}>
              <Tree
                multiple
                checkable
                onCheck={this.onCheck}
                onExpand={this.onExpand}
                checkedKeys={checkedKeys}
                expandedKeys={this.state.expandedKeys}
                autoExpandParent={!!this.state.filterKey.trim()}
              >
                { toTreeNode(findNodes || nodes, this.state.findKeys) }
              </Tree>
            </div>
            <div>&nbsp;</div>
            <Row type="flex" justify="center">
              <Col span="24">
                <label>已选择 {checkedKeys.length} 个用户：</label>
              </Col>
            </Row>
            <div>&nbsp;</div>
            <Row type="flex" justify="center" style={{ height: 60, overflow: 'auto' }}>
              <Col span="24">
                  {leaves.map(item => {
                    if (item && item.key) {
                      return <Tag
                        closable
                        key={ '' + item.key}
                        color="#108ee9"
                        afterClose={ () => this.onTagDelete(Number(item.key.split(':')[1])) }
                      >{item.title}[{(item.key).split(':')[1]}]</Tag>
                    }
                    return null;
                  })}
              </Col>
            </Row>
          </div>
        </Spin>
      </Modal>
    );
  }
}
