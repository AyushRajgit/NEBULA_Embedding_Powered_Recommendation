import { api } from './api';

let inFlightVectorBuild;

export function buildMovieVectorIndex() {
  if (inFlightVectorBuild) return inFlightVectorBuild;
  inFlightVectorBuild = api.post('/api/movies/embedding/createVector')
    .then(({ data }) => data)
    .finally(() => { inFlightVectorBuild = undefined; });
  return inFlightVectorBuild;
}
