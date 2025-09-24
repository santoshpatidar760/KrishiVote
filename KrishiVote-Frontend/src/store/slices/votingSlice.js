import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  polls: [],
  currentPoll: null,
  userVotes: [],
  loading: false,
  error: null,
  filters: {
    status: [],
    region: [],
    dateRange: {
      start: null,
      end: null,
    },
  },
  statistics: {
    totalPolls: 0,
    activePolls: 0,
    participationRate: 0,
    topCrops: [],
  },
  pagination: {
    page: 0,
    size: 10,
    total: 0,
  },
};

const votingSlice = createSlice({
  name: 'voting',
  initialState,
  reducers: {
    setLoading: (state, action) => {
      state.loading = action.payload;
    },
    setError: (state, action) => {
      state.error = action.payload;
    },
    setPolls: (state, action) => {
      state.polls = action.payload;
    },
    addPoll: (state, action) => {
      state.polls.push(action.payload);
    },
    updatePoll: (state, action) => {
      const index = state.polls.findIndex(p => p.id === action.payload.id);
      if (index !== -1) {
        state.polls[index] = action.payload;
      }
    },
    removePoll: (state, action) => {
      state.polls = state.polls.filter(p => p.id !== action.payload);
    },
    setCurrentPoll: (state, action) => {
      state.currentPoll = action.payload;
    },
    setUserVotes: (state, action) => {
      state.userVotes = action.payload;
    },
    addVote: (state, action) => {
      state.userVotes.push(action.payload);
      // Update poll results
      const poll = state.polls.find(p => p.id === action.payload.pollId);
      if (poll) {
        poll.totalVotes += 1;
        const result = poll.results.find(r => r.cropId === action.payload.cropId);
        if (result) {
          result.votes += 1;
        } else {
          poll.results.push({
            cropId: action.payload.cropId,
            votes: 1,
            percentage: 0,
          });
        }
        // Recalculate percentages
        poll.results.forEach(r => {
          r.percentage = (r.votes / poll.totalVotes) * 100;
        });
      }
    },
    setFilters: (state, action) => {
      state.filters = { ...state.filters, ...action.payload };
    },
    setStatistics: (state, action) => {
      state.statistics = action.payload;
    },
    setPagination: (state, action) => {
      state.pagination = { ...state.pagination, ...action.payload };
    },
    clearFilters: (state) => {
      state.filters = initialState.filters;
    },
  },
});

export const {
  setLoading,
  setError,
  setPolls,
  addPoll,
  updatePoll,
  removePoll,
  setCurrentPoll,
  setUserVotes,
  addVote,
  setFilters,
  setStatistics,
  setPagination,
  clearFilters,
} = votingSlice.actions;

export default votingSlice.reducer;
