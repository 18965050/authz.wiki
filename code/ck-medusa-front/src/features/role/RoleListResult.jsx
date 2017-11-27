import React from 'react';
import { Table, Button, Icon, Dropdown, Menu, message, Alert, Card, Row, Col, Tag } from 'antd';
import moment from 'moment';
import RoleRelateUserTree from './RoleRelateUserTree';
import RoleRelatePermTree from './RoleRelatePermTree';
import authHelper from '../../authHelper';
import { rndstr } from '../../common/uuid';
import {
  ROLE_TYPE_PRESET,
  ROLE_TYPE_NEWSET,
  ROLE_STATUS_ENABLE,
  ROLE_STATUS_DISABLE,
  ROLE_KEY_SUPER,
  PE_AUTH_ADMIN,
  PE_AUTH_ADMIN_VIEW,
} from './redux/constants';
const { isPermitted }  = authHelper.pmsUtils;

const pagination = {
  current: 1,
  pageSize: 2,
  defaultPageSize: 2,
  pageSizeOptions: ['2', '10', '20', '30', '40'],
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: total => `共搜索到 ${total} 条数据`
};

const roleInitial = {
  roleId: undefined,
  name: '',
  key: '',
  type: ROLE_TYPE_NEWSET,
  status: ROLE_STATUS_ENABLE,
  description: '',
};

class RoleListResult extends React.Component {

  constructor(props) {
    super(props);
  }

  shouldComponentUpdate(nextProps, nextState) {
    return this.props.result !== nextProps.result
      || this.props.loading !== nextProps.loading
      || this.props.perm !== nextProps.perm
      || this.props.user !== nextProps.user
      || this.state !== nextState
  }

  onNewRoleClick = () => {
    this.props.onRoleEditInitial({ ...roleInitial, key: rndstr() })
  }

  onEnableOrDisableClick = (roleId, status) => {
    this.props.onRoleStatusChange({ roleId, status }, (res) => {
      message.success(`角色状态更新成功`, 2.5);
      this.props.onRoleSearchSubmit(this.props.search);
    });
  }

  onBatchAddPermsClick = () => {
    const roleIds = this.props.result.selects;
    if (!(roleIds && roleIds.length)) {
      message.error(`至少选择一个角色`, 2.5);
      return;
    }
    this.props.onBatchRoleRelatePermsInit();
  }

  onChange = (pagination, filters, sorter) => {
    let search = { limit: pagination.pageSize, pageIndex: pagination.current };
    if (sorter) {
      search = { ...search, sortFieldList: sorter.field, sortTypeList: sorter.order === 'ascend' ? 'ASC' : 'DESC' };
    }
    this.props.onRoleSearchChange(search);
    this.props.onRoleSearchSubmit({ ...this.props.search, ...search });
  }

  render() {
    const { onRoleResultSelect, onRoleRelatePermsInit, onRoleRelateUserInit, onRoleRelateUserChange, onRoleRelatePermChange, search, result } = this.props;
    const _onBatchRelatePermsClick = this.onBatchAddPermsClick;

    const rowSelection = {
      selectedRowKeys: result.selects,
      onChange: (selectedRowKeys, selectedRows) => {
        onRoleResultSelect(selectedRowKeys);
      },
    };

    const _pagination = {
      ...pagination,
      current: result.currentPage || search.pageIndex,
      pageSize: search.limit || 10,
      total: result.totalCount || search.limit,
    };
    const moreMenus = (record) => {
      return (
        <Menu>
          <Menu.Item>
            {record.status == ROLE_STATUS_ENABLE ?
              <a onClick={() => this.onEnableOrDisableClick(record.roleId, ROLE_STATUS_DISABLE)}
                 className="item">禁用</a> :
              <a onClick={() => this.onEnableOrDisableClick(record.roleId, ROLE_STATUS_ENABLE)} className="item">启用</a>}
          </Menu.Item>
          <Menu.Item>
            <a onClick={() => this.props.onRoleEditInitial({ ...record })} className="item">编辑</a>
          </Menu.Item>
        </Menu>
      );
    };
    const expandedRowRender = record => (
      <div>
        <Alert
          message = {`描述： ${record.description || ''}`}
          type="success"
          showIcon
        />
        <div style={{ marginTop: '12px' }}>
          <Row gutter={16}>
            <Col span={12}>
                <Card title="已关联用户">
                  <RoleRelateUserTree {...this.props} roleId={record.roleId} />
                </Card>
            </Col>
            <Col span={12}>
              <Card title="已绑定权限">
                <RoleRelatePermTree {...this.props} roleId={record.roleId} />
              </Card>
            </Col>
          </Row>
        </div>
      </div>
    );
    const columns = [{
      title: 'ID',
      dataIndex: 'roleId',
      key: 'id',
      width: 90,
    }, {
      title: '名称',
      dataIndex: 'name',
      key: 'name',
    }, {
      title: 'KEY',
      dataIndex: 'key',
      key: 'key',
    }, {
      title: '类型',
      dataIndex: 'type',
      key: 'type',
      width: 60,
      render(text, record) {
        return record.type === ROLE_TYPE_PRESET ? <Tag color="#2db7f5">内置</Tag> : <Tag>自建</Tag>;
      }
    }, {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 60,
      render(text, record) {
        return record.status === ROLE_STATUS_ENABLE ? <Tag color="#87d068">启用</Tag> : <Tag color="#f50">停用</Tag>;
      }
    }, {
      title: '修改人',
      dataIndex: 'modifyName',
      key: 'modifyName',
      width: 90,
    }, {
      title: '修改时间',
      dataIndex: 'modifyTime',
      key: 'modifyTime',
      width: 150,
      sorter: true,
      render(text, record) {
        if (record.modifyTime) {
          const mTime = moment(record.modifyTime);
          return (<div>{mTime.format('YYYY/MM/DD HH:mm:ss')}</div>);
        }
        return null;
      },
    }, {
      title: '操作',
      key: 'operation',
      width: 180,
      render(text, record) {
        return (
          <span>
            <a
              onClick={() => onRoleRelateUserInit({ roleId: record.roleId, name: record.name }, () => onRoleRelateUserChange({ visible: true }))}
            >
              关联用户
            </a>
            {
              record.key === ROLE_KEY_SUPER ? null : (
                  <span><span className="ant-divider" />
                  <a onClick={() => onRoleRelatePermsInit({ roleId: record.roleId, name: record.name }, () => onRoleRelatePermChange({
                    visible: true,
                    batch: false
                  }))}>绑定权限</a>
                </span>)
            }
            {record.type === ROLE_TYPE_PRESET ? null : (
                <span>
              <span className="ant-divider" />
              <Dropdown overlay={moreMenus({ ...record })} trigger={['hover']}>
              <a className="ant-dropdown-link">
                更多<Icon type="down" />
              </a>
              </Dropdown>
            </span>)
            }
          </span>
        );
      },
    },];

    {
      if (!isPermitted(PE_AUTH_ADMIN)) {
        columns.pop();
      }
    }

    return (
      <div>
        <div style={{ marginTop: 8, marginBottom: 8 }}>
          <Button type="primary"
                  onClick={() => this.props.onRoleSearchSubmit(this.props.search) }>刷新角色列表</Button>
          { isPermitted(PE_AUTH_ADMIN) ? (
              <span>
              <Button style={{ marginLeft: 8 }} type="primary"
                      onClick={() => this.onNewRoleClick()}>添加角色</Button>
              <Button style={{ marginLeft: 8 }} type="primary"
                      onClick={() => _onBatchRelatePermsClick()}>批量增加权限</Button>
              <span style={{ marginLeft: 8 }}>
              { result.selects.length ?
                <Tag closable onClose={() => onRoleResultSelect([])}>已选择 {result.selects.length} 个角色</Tag> : null }
              </span>
                  </span>
            ) : null}
        </div>
        <Table
          columns={columns}
          rowSelection={isPermitted(PE_AUTH_ADMIN) ? rowSelection : null}
          expandedRowRender={expandedRowRender}
          dataSource={result.dataList}
          loading={this.props.loading}
          pagination={_pagination }
          onChange={this.onChange}
          rowKey={record => record.roleId}
        />
      </div>
    );
  }
}
export default RoleListResult;



