import { api } from './api';

export async function importPopularMoviePage(page) {
  const { data } = await api.get(`/api/database/addMovie/${page}`);
  return data;
}
