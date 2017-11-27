import API from '../common/apiutils';

export const syncCache = API.createFetchJson({
  url: '/cache/cache/sync',
  method: API.METHODS.POST,
});
